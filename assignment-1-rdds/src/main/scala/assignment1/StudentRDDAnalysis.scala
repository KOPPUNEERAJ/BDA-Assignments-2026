package assignment1

import org.apache.spark.{SparkConf, SparkContext}
import scala.io.Source

case class Student(
    studentId: String,
    name: String,
    department: String,
    semester: Int,
    marks: Double
)

object StudentRDDAnalysis {
  private def parseStudent(line: String): Student = {
    val parts = line.split(",", -1).map(_.trim)
    require(parts.length == 5, s"Expected 5 CSV columns, got ${parts.length}: $line")
    Student(
      studentId = parts(0),
      name = parts(1),
      department = parts(2),
      semester = parts(3).toInt,
      marks = parts(4).toDouble
    )
  }

  def main(args: Array[String]): Unit = {
    val input = args.headOption.getOrElse("assignment-1-rdds/data/students.csv")
    val conf = new SparkConf()
      .setAppName("Assignment 1 - Student Performance with RDDs")
      .setIfMissing("spark.master", "local[*]")
      .set("spark.ui.enabled", "true")
    val sc = new SparkContext(conf)
    sc.setLogLevel("WARN")

    try {
      println("\n=== ASSIGNMENT 1: STUDENT PERFORMANCE USING SPARK RDDs ===")
      println(s"Input CSV: $input")

      // This coursework CSV is deliberately small, so first create a Scala
      // collection of Student objects and then parallelize it as requested.
      // For large production datasets, use sc.textFile(input) directly so the
      // file is read in distributed partitions instead of collecting on driver.
      val source = Source.fromFile(input, "UTF-8")
      val studentCollection = try {
        source.getLines()
          .drop(1) // remove the CSV header
          .filter(_.trim.nonEmpty)
          .map(parseStudent)
          .toVector
      } finally {
        source.close()
      }
      require(studentCollection.nonEmpty, s"No student records found in $input")

      println(s"Scala collection created with ${studentCollection.size} Student objects.")
      val partitionCount = math.max(1, math.min(studentCollection.size, sc.defaultParallelism))
      val studentsRDD = sc.parallelize(studentCollection, partitionCount).cache()
      println(s"Converted the Student collection into an RDD using sc.parallelize().")
      println(s"Number of RDD partitions: ${studentsRDD.getNumPartitions}")

      println("\n1) All student records:")
      studentsRDD.collect().sortBy(_.studentId).foreach(println)

      // TRANSFORMATIONS are lazy: these expressions build lineage but do not
      // return result data to the driver until an ACTION is called.
      println("\n2) Transformation declared: filter marks > 75. No result has been collected yet.")
      val above75RDD = studentsRDD.filter(_.marks > 75.0)
      println("ACTION: collect() now executes the filter lineage.")
      above75RDD.collect().sortBy(_.marks).foreach(println)

      println("\n3) Number of students in each department (map + reduceByKey):")
      val departmentCounts = studentsRDD
        .map(student => (student.department, 1))
        .reduceByKey(_ + _)
      departmentCounts.collect().sortBy(_._1).foreach { case (department, count) =>
        println(f"$department%-12s $count%d")
      }

      println("\n4) Overall average marks of all students:")
      val (totalMarks, totalStudents) = studentsRDD
        .map(student => (student.marks, 1L))
        .reduce { case ((sumA, countA), (sumB, countB)) =>
          (sumA + sumB, countA + countB)
        }
      val overallAverage = totalMarks / totalStudents
      println(f"Total marks: $totalMarks%.2f | Student count: $totalStudents%d | Overall average: $overallAverage%.2f")

      println("\n5) Average marks in each department:")
      val departmentAverages = studentsRDD
        .map(student => (student.department, (student.marks, 1L)))
        .reduceByKey { case ((sumA, countA), (sumB, countB)) =>
          (sumA + sumB, countA + countB)
        }
        .mapValues { case (sum, count) => sum / count }
      departmentAverages.collect().sortBy(_._1).foreach { case (department, average) =>
        println(f"$department%-12s $average%.2f")
      }

      println("\n6) Student with the highest marks:")
      val highest = studentsRDD.reduce { (left, right) =>
        if (left.marks >= right.marks) left else right
      }
      println(highest)

      println("\n7) Additional transformation/action example:")
      val departmentMarkPairs = studentsRDD.map(s => (s.department, s.marks))
      println("RDD lineage before the action (toDebugString):")
      println(departmentMarkPairs.reduceByKey(_ + _).toDebugString)
      println(s"Action count() returns ${departmentMarkPairs.count()} student rows.")

      println("\n8) RDD transformation vs action:")
      println("Transformations: map, filter, reduceByKey. They create new RDDs lazily.")
      println("Actions: collect, count, reduce. They trigger execution and return/produce results.")
      println("\n9) DAG and cluster execution:")
      println("The lineage above shows dependencies between RDDs. reduceByKey introduces a shuffle.")
      println("Open the Spark UI while the application runs (default http://localhost:4040).")
      println("Jobs -> Stages -> DAG Visualization shows stages, tasks, and shuffle boundaries.")
      println("Spark partitions work into tasks; executors run tasks in parallel on worker nodes.")
      println("\nAssignment 1 completed successfully.")
    } finally {
      sc.stop()
    }
  }
}
