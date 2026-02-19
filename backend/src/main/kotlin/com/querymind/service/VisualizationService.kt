package com.querymind.service

import com.querymind.model.dto.ColumnMeta
import org.springframework.stereotype.Service

@Service
class VisualizationService {

    enum class ChartType { BAR, LINE, PIE, STAT, TABLE }

    fun inferChartType(columns: List<ColumnMeta>, rows: List<List<Any?>>, rowCount: Int): ChartType {
        if (columns.isEmpty() || rows.isEmpty()) return ChartType.TABLE

        // STAT: exactly 1 row, 1 numeric column
        if (rowCount == 1 && columns.size == 1 && isNumericType(columns[0].type)) {
            return ChartType.STAT
        }

        if (columns.size == 2) {
            val firstType = columns[0].type
            val secondType = columns[1].type

            // LINE: date/timestamp + numeric
            if (isDateType(firstType) && isNumericType(secondType)) {
                return ChartType.LINE
            }

            // PIE: text + numeric, ≤ 8 rows
            if (isTextType(firstType) && isNumericType(secondType) && rowCount <= 8) {
                return ChartType.PIE
            }

            // BAR: text + numeric, ≤ 20 rows
            if (isTextType(firstType) && isNumericType(secondType) && rowCount <= 20) {
                return ChartType.BAR
            }
        }

        return ChartType.TABLE
    }

    private fun isNumericType(type: String): Boolean {
        val t = type.uppercase()
        return t in setOf(
            "INT4", "INT8", "INT2", "INTEGER", "BIGINT", "SMALLINT",
            "NUMERIC", "DECIMAL", "FLOAT4", "FLOAT8", "REAL", "DOUBLE PRECISION",
            "SERIAL", "BIGSERIAL", "MONEY", "int4", "int8", "float8", "numeric"
        ) || t.startsWith("NUMERIC") || t.startsWith("DECIMAL")
    }

    private fun isDateType(type: String): Boolean {
        val t = type.uppercase()
        return t in setOf(
            "DATE", "TIMESTAMP", "TIMESTAMPTZ",
            "TIMESTAMP WITHOUT TIME ZONE", "TIMESTAMP WITH TIME ZONE"
        )
    }

    private fun isTextType(type: String): Boolean {
        val t = type.uppercase()
        return t in setOf(
            "VARCHAR", "TEXT", "CHAR", "CHARACTER VARYING", "CHARACTER", "NAME", "BPCHAR"
        ) || t.startsWith("VARCHAR") || t.startsWith("CHAR")
    }
}
