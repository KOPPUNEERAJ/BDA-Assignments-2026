package assignment3

import org.apache.spark.SparkConf
import org.apache.spark.ml.{Estimator, Pipeline, PipelineModel, PipelineStage}
import org.apache.spark.ml.classification.{DecisionTreeClassifier, LogisticRegression, RandomForestClassifier}
import org.apache.spark.ml.feature.{Imputer, StandardScaler, VectorAssembler}
import org.apache.spark.sql.{DataFrame, Row, SparkSession}
import org.apache.spark.sql.functions._
import org.apache.spark.sql.types.DoubleType

object DiabetesMLPipeline {
  private val featureColumns = Array(
    "Pregnancies", "Glucose", "BloodPressure", "SkinThickness",
    "Insulin", "BMI", "DiabetesPedigreeFunction", "Age"
  )
  // In this dataset, zero is a missing-value marker for these clinical
  // measurements. Zero pregnancies is valid, so it is not changed.
  private val zeroMeansMissing = Set(
    "Glucose", "BloodPressure", "SkinThickness", "Insulin", "BMI"
  )

  case class Scores(accuracy: Double, precision: Double, recall: Double, f1: Double)
  case class ModelResult(name: String, model: PipelineModel, scores: Scores)

  private def prepareFeatures(input: DataFrame): DataFrame = {
    featureColumns.foldLeft(input) { (df, field) =>
      val missing = if (zeroMeansMissing.contains(field)) {
        col(field).isNull || (col(field) === 0.0)
      } else {
        col(field).isNull
      }
      df.withColumn(field, when(missing, lit(Double.NaN)).otherwise(col(field)))
    }
  }

  private def safeDivide(numerator: Long, denominator: Long): Double =
    if (denominator == 0L) 0.0 else numerator.toDouble / denominator.toDouble

  private def calculateScores(predictions: DataFrame): Scores = {
    val counts = predictions.agg(
      sum(when(col("label") === 1.0 && col("prediction") === 1.0, 1L).otherwise(0L)).as("tp"),
      sum(when(col("label") === 0.0 && col("prediction") === 0.0, 1L).otherwise(0L)).as("tn"),
      sum(when(col("label") === 0.0 && col("prediction") === 1.0, 1L).otherwise(0L)).as("fp"),
      sum(when(col("label") === 1.0 && col("prediction") === 0.0, 1L).otherwise(0L)).as("fn")
    ).first()

    val tp = counts.getAs[Long]("tp")
    val tn = counts.getAs[Long]("tn")
    val fp = counts.getAs[Long]("fp")
    val fn = counts.getAs[Long]("fn")
    val accuracy = safeDivide(tp + tn, tp + tn + fp + fn)
    val precision = safeDivide(tp, tp + fp)
    val recall = safeDivide(tp, tp + fn)
    val f1 = if (precision + recall == 0.0) 0.0
      else 2.0 * precision * recall / (precision + recall)
    Scores(accuracy, precision, recall, f1)
  }

  def main(args: Array[String]): Unit = {
    val input = args.headOption.getOrElse("assignment-3-mllib/data/diabetes.csv")
    val conf = new SparkConf()
      .setAppName("Assignment 3 - Diabetes Classification with Spark MLlib")
      .setIfMissing("spark.master", "local[*]")
      .set("spark.ui.enabled", "true")
    val spark = SparkSession.builder().config(conf).getOrCreate()
    spark.sparkContext.setLogLevel("WARN")

    try {
      println("\n=== ASSIGNMENT 3: HEALTHCARE DISEASE PREDICTION USING SPARK MLlib ===")
      println(s"Input CSV: $input")

      val raw = spark.read.option("header", "true").option("inferSchema", "true").csv(input)
      println("\n1) Dataset schema and sample:")
      raw.printSchema()
      println(s"Raw record count: ${raw.count()}")
      raw.show(5, truncate = false)

      val numeric = (featureColumns :+ "Outcome").foldLeft(raw) { (df, field) =>
        df.withColumn(field, col(field).cast(DoubleType))
      }

      println("\n2) Data quality checks:")
      val invalidTarget = numeric.filter(
        col("Outcome").isNull || !col("Outcome").isin(0.0, 1.0)
      )
      println(s"Rows with missing/invalid target: ${invalidTarget.count()}")

      zeroMeansMissing.toSeq.sorted.foreach { field =>
        val zeroCount = numeric.filter(col(field) === 0.0).count()
        println(s"$field zero values treated as missing: $zeroCount")
      }

      val negativeFeatureCondition = featureColumns
        .map(field => col(field) < 0.0)
        .reduce(_ || _)
      val invalidFeatureRows = numeric.filter(negativeFeatureCondition)
      println(s"Rows with negative feature values: ${invalidFeatureRows.count()}")

      val modelData = prepareFeatures(
        numeric.filter(
          col("Outcome").isNotNull &&
          col("Outcome").isin(0.0, 1.0) &&
          !negativeFeatureCondition
        )
      ).cache()

      val usableCount = modelData.count()
      println(s"Rows retained for modeling: $usableCount")
      println("Missing marker zeros in selected measurements are converted to NaN and imputed with training-set medians.")

      println("\n3) Training/test split (80% / 20%, fixed seed 42):")
      val Array(train, test) = modelData.randomSplit(Array(0.8, 0.2), seed = 42L)
      println(s"Training records: ${train.count()}")
      println(s"Testing records: ${test.count()}")

      println("\n4) Building the MLlib preprocessing and classification pipelines:")
      println("Imputer(median) -> VectorAssembler -> StandardScaler -> classifier")
      val imputedColumns = featureColumns.map(_ + "_imputed")

      val estimators: Seq[(String, Estimator[_])] = Seq(
        ("Logistic Regression",
          new LogisticRegression()
            .setLabelCol("Outcome")
            .setFeaturesCol("features")
            .setMaxIter(100)
            .setRegParam(0.01)),
        ("Decision Tree",
          new DecisionTreeClassifier()
            .setLabelCol("Outcome")
            .setFeaturesCol("features")
            .setMaxDepth(5)
            .setSeed(42L)),
        ("Random Forest",
          new RandomForestClassifier()
            .setLabelCol("Outcome")
            .setFeaturesCol("features")
            .setNumTrees(80)
            .setMaxDepth(6)
            .setSeed(42L))
      )

      println("\n5) Train and evaluate all three models:")
      val results = estimators.map { case (name, estimator) =>
        val imputer = new Imputer()
          .setStrategy("median")
          .setInputCols(featureColumns)
          .setOutputCols(imputedColumns)
          .setMissingValue(Double.NaN)

        val assembler = new VectorAssembler()
          .setInputCols(imputedColumns)
          .setOutputCol("rawFeatures")

        val scaler = new StandardScaler()
          .setInputCol("rawFeatures")
          .setOutputCol("features")
          .setWithMean(true)
          .setWithStd(true)

        val stages: Array[PipelineStage] = Array(imputer, assembler, scaler, estimator)
        val pipelineModel = new Pipeline().setStages(stages).fit(train)

        val predictions = pipelineModel.transform(test)
          .select(col("Outcome").as("label"), col("prediction"))
        val scores = calculateScores(predictions)

        println(f"$name%-22s accuracy=${scores.accuracy}%.4f precision=${scores.precision}%.4f recall=${scores.recall}%.4f F1=${scores.f1}%.4f")
        ModelResult(name, pipelineModel, scores)
      }

      println("\n6) Performance comparison (positive class = Outcome 1):")
      println(f"${"Model"}%-22s ${"Accuracy"}%-10s ${"Precision"}%-11s ${"Recall"}%-10s ${"F1-score"}")
      results.foreach { result =>
        println(f"${result.name}%-22s ${result.scores.accuracy}%-10.4f ${result.scores.precision}%-11.4f ${result.scores.recall}%-10.4f ${result.scores.f1}%.4f")
      }

      val best = results.maxBy(_.scores.f1)
      println(s"\n7) Best model selected using test-set F1-score: ${best.name}")
      println(f"Best-model test F1: ${best.scores.f1}%.4f")

      println("\n8) Predicting two new example patient records:")
      val featureSchema = modelData.select(featureColumns.map(col): _*).schema
      val sampleRows = Seq(
        Row(1.0, 120.0, 70.0, 20.0, 79.0, 25.0, 0.30, 28.0),
        Row(6.0, 165.0, 88.0, 35.0, 200.0, 36.0, 0.75, 45.0)
      )
      val sampleData = spark.createDataFrame(spark.sparkContext.parallelize(sampleRows), featureSchema)
      val sampleInput = prepareFeatures(sampleData)
      best.model.transform(sampleInput)
        .select("Pregnancies", "Glucose", "BMI", "Age", "prediction", "probability")
        .show(truncate = false)

      println("\n9) Interpretation and limitations:")
      println("The printed prediction is the model's class output (0 or 1), not a clinical diagnosis.")
      println("The best model is chosen only for this fixed random split and seed; results can vary with data and split.")
      println("This historical educational dataset is small and not a substitute for representative, current clinical data.")
      println("\nAssignment 3 completed successfully.")
    } finally {
      spark.stop()
    }
  }
}
