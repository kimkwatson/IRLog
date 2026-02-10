package com.example.metabolic

// import java library for date and time
import java.time.LocalDateTime // timestamps
import java.io.FileOutputStream // open a stream that can write bytes to a file
import java.io.OutputStream // output pipe for writing data from bytes
import java.io.File // represent a file path on disk
import java.time.format.DateTimeFormatter
import kotlin.math.round

val LOG_FILE = File("metabolic-log.csv")

class Log {
    // write data to csv file
    fun OutputStream.writeCsv(entries: List<CsvEntry>) {
        val writer = bufferedWriter()
        // writer.write("Date/Time,Glucose,Ketones,Ratio,Feedback")
        // writer.newLine()
        entries.forEach {
            writer.write("${it.timestamp},${it.glucose},${it.ketones},${it.ratio},\"${it.feedback}\"")
            writer.newLine()
        }
        writer.flush()
    }

    fun getTrends(): List<String> {
        if (!LOG_FILE.exists()) {
            return emptyList()
        } else {
            val lines = LOG_FILE.readLines()
            return lines
        }
    }

    fun showTrends(lines: List<String>) {

        // only show 10 most recent lines
        val recentLines = if (lines.size > 10) lines.takeLast(10) else lines
        println("Showing your 10 most recent entries:\n")

        // parse csv lines and print metabolic log
        for (line in recentLines) {
            // split string by commas
            val columns = line.split(",")
            val dateTime = LocalDateTime.parse(columns[0])
            val formatter = DateTimeFormatter.ofPattern("MMM d, yyyy")
            val timestamp = dateTime.format(formatter)
            val glucose = round(columns[1].toDouble())
            val ketones = round(columns[2].toDouble())
            val ratio = round(columns[3].toDouble())
            val feedback = columns.getOrElse(4) { "" }
            println("Date: $timestamp")
            println("Glucose: $glucose")
            println("Ketones: $ketones")
            println("Ratio: $ratio")
            println("Feedback: $feedback\n")
        }
    }
}
