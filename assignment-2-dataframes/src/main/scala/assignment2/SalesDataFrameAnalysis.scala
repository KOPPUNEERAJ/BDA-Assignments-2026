package assignment2

import org.apache.spark.SparkConf
import org.apache.spark.sql.{DataFrame, SparkSession}
import org.apache.spark.sql.functions._

object SalesDataFrameAnalysis {
  def main(args: Array[String]): Unit = {
    val input = args.headOption.getOrElse("assignment-2-dataframes/data/sales_transactions.csv")
    val conf = new SparkConf()
      .setAppName("Assignment 2 - Sales Analysis with DataFrames")
      .setIfMissing("spark.master", "local[*]")
      .set("spark.ui.enabled", "true")
    val spark = SparkSession.builder().config(conf).getOrCreate()
    spark.sparkContext.setLogLevel("WARN")

    try {
      println("\n=== ASSIGNMENT 2: SALES PROCESSING USING SPARK DATAFRAMES ===")
      println(s"Input CSV: $input")

      // Read as strings first so invalid numeric/date values can be detected instead
      // of being silently converted or causing schema inference to fail.
      val raw = spark.read
        .option("header", "true")
        .option("mode", "PERMISSIVE")
        .csv(input)

      println("\n1) Raw dataset schema and structure:")
      raw.printSchema()
      println(s"Raw row count: ${raw.count()}")
      raw.show(10, truncate = false)

      val typed = raw
        .withColumn("QuantitySold", col("QuantitySold").cast("int"))
        .withColumn("UnitPrice", col("UnitPrice").cast("double"))
        .withColumn("TransactionDate", to_date(col("TransactionDate"), "yyyy-MM-dd"))

      val validCondition =
        col("TransactionID").isNotNull &&
        col("ProductName").isNotNull &&
        col("Category").isNotNull &&
        col("StoreLocation").isNotNull &&
        col("QuantitySold").isNotNull && (col("QuantitySold") > 0) &&
        col("UnitPrice").isNotNull && (col("UnitPrice") > 0.0) &&
        col("TransactionDate").isNotNull

      val invalid = typed.filter(!validCondition)
      val invalidCount = invalid.count()
      println(s"\n2) Invalid/missing records detected: $invalidCount")
      if (invalidCount > 0) invalid.show(truncate = false)

      val validSales = typed.filter(validCondition)
      println(s"Valid transaction count after validation: ${validSales.count()}")

      // Derived metric: revenue for a transaction = quantity sold * unit price.
      val sales = validSales
        .withColumn("TotalSalesAmount", round(col("QuantitySold") * col("UnitPrice"), 2))
        .cache()

      println("\n3) Total sales amount for each transaction:")
      sales.select("TransactionID", "ProductName", "QuantitySold", "UnitPrice",
        "TotalSalesAmount", "StoreLocation", "TransactionDate")
        .orderBy("TransactionID")
        .show(50, truncate = false)

      println("\n4) Total revenue by product category:")
      val categoryRevenue = sales.groupBy("Category")
        .agg(round(sum("TotalSalesAmount"), 2).as("TotalRevenue"))
        .orderBy(desc("TotalRevenue"))
      categoryRevenue.show(truncate = false)

      println("\n5) Top five best-selling products (ranked by total units sold):")
      val topProducts = sales.groupBy("ProductName")
        .agg(
          sum("QuantitySold").as("UnitsSold"),
          round(sum("TotalSalesAmount"), 2).as("ProductRevenue")
        )
        .orderBy(desc("UnitsSold"), desc("ProductRevenue"))
        .limit(5)
      topProducts.show(truncate = false)

      println("\n6) Location-wise revenue:")
      val locationRevenue = sales.groupBy("StoreLocation")
        .agg(round(sum("TotalSalesAmount"), 2).as("TotalRevenue"))
        .orderBy(desc("TotalRevenue"))
      locationRevenue.show(truncate = false)

      println("\n7) Transactions where total sales amount exceeds Rs. 10,000:")
      sales.filter(col("TotalSalesAmount") > 10000)
        .orderBy(desc("TotalSalesAmount"))
        .show(truncate = false)

      println("\n8) Grouping, aggregation, sorting, and filtering are demonstrated above.")
      println("\n9) RDD vs DataFrame comparison (category revenue):")

      val rddRevenue = sales.select("Category", "TotalSalesAmount").rdd
        .map(row => (row.getString(0), row.getDouble(1)))
        .mapValues(amount => (amount, 1L))
        .reduceByKey { case ((sumA, countA), (sumB, countB)) =>
          (sumA + sumB, countA + countB)
        }
        .mapValues { case (sum, _) => math.round(sum * 100.0) / 100.0 }
        .collect()
        .sortBy(_._1)

      println("RDD result:")
      rddRevenue.foreach { case (category, revenue) =>
        println(f"$category%-15s Rs. $revenue%.2f")
      }
      println("DataFrame result:")
      categoryRevenue.collect().sortBy(_.getString(0)).foreach { row =>
        println(f"${row.getString(0)}%-15s Rs. ${row.getDouble(1)}%.2f")
      }

      println("\n10) Lazy evaluation and query optimization:")
      val plannedQuery = sales.groupBy("StoreLocation")
        .agg(sum("TotalSalesAmount").as("Revenue"))
        .filter(col("Revenue") > 10000)
      println("The DataFrame transformations above build a logical plan lazily.")
      println("The following explain('extended') displays parsed, analyzed, optimized, and physical plans:")
      plannedQuery.explain("extended")
      println("An action such as show(), count(), or collect() triggers execution.")
      println(s"Action count() on the cached cleaned sales DataFrame: ${sales.count()}")

      println("\n11) Spark UI:")
      println("Open http://localhost:4040 while this application is running.")
      println("Use SQL tab for query plans and Jobs/Stages for execution DAGs.")

      // Optional pause for capturing genuine Spark UI screenshots. It is off
      // by default, so automated CI execution is not delayed.
      val holdSeconds = sys.env.get("SPARK_UI_HOLD_SECONDS")
        .flatMap(value => scala.util.Try(value.toInt).toOption)
        .filter(_ > 0)
        .getOrElse(0)
      if (holdSeconds > 0) {
        println(s"Keeping Spark UI available for $holdSeconds seconds for evidence capture.")
        println("Open http://localhost:4040 and capture SQL, Jobs, Stages, and DAG views.")
        Thread.sleep(holdSeconds.toLong * 1000L)
      }

      println("\nAssignment 2 completed successfully.")
    } finally {
      spark.stop()
    }
  }
}
