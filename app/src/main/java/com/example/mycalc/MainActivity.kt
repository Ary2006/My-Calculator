package com.example.mycalc

import android.annotation.SuppressLint
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.enableEdgeToEdge
import java.util.Stack
import com.example.mycalc.databinding.ActivityMainBinding


class MainActivity : AppCompatActivity()
{
    private lateinit var binding: ActivityMainBinding

    @SuppressLint("SetTextI18n")

    override fun onCreate(savedInstanceState: Bundle?)
    {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        fun precedence(op: Char): Int
        {
            return when (op)
            {
                '+', '-' -> 1
                '*', '/' -> 2
                else -> -1
            }
        }

        fun applyOp(a: Double, b: Double, op: Char): Double
        {
            return when (op)
            {
                '+' -> a + b
                '-' -> a - b
                '*' -> a * b
                '/' -> {
                    if (b == 0.0) throw ArithmeticException("Divide by zero")
                    a / b
                }
                else -> 0.0
            }
        }

        fun calculate(expression: String): Double
        {
            val values = Stack<Double>()
            val ops = Stack<Char>()
            var i = 0

            while (i < expression.length) {
                when {
                    expression[i] == ' ' -> i++

                    expression[i].isDigit() || expression[i] == '.' -> {
                        val sb = StringBuilder()
                        while (i < expression.length && (expression[i].isDigit() || expression[i] == '.')) {
                            sb.append(expression[i])
                            i++
                        }
                        values.push(sb.toString().toDouble())
                        continue
                    }

                    expression[i] == '%' -> {
                        if (values.isEmpty()) {
                            throw ArithmeticException("Invalid percentage")
                        }
                        values.push(values.pop() / 100.0)
                    }

                    expression[i] in "+-*/" -> {
                        while (ops.isNotEmpty() && precedence(ops.peek()) >= precedence(expression[i])) {
                            val b = values.pop()
                            val a = values.pop()
                            val op = ops.pop()
                            values.push(applyOp(a, b, op))
                        }
                        ops.push(expression[i])
                    }
                }
                i++
            }

            while (ops.isNotEmpty()) {
                val b = values.pop()
                val a = values.pop()
                val op = ops.pop()
                values.push(applyOp(a, b, op))
            }

            return values.pop()
        }


        fun bindButton(button: Button, value: String)
        {
            button.setOnClickListener {
                binding.EditTextId.append(value)
                binding.EditTextId.setSelection(binding.EditTextId.text.length)
            }
        }

        bindButton(binding.btn14, "\u00F7")

        bindButton(binding.btn21, "7")
        bindButton(binding.btn22, "8")
        bindButton(binding.btn23, "9")
        bindButton(binding.btn24, "\u00D7")

        bindButton(binding.btn31, "4")
        bindButton(binding.btn32, "5")
        bindButton(binding.btn33, "6")
        bindButton(binding.btn34, "-")

        bindButton(binding.btn41, "1")
        bindButton(binding.btn42, "2")
        bindButton(binding.btn43, "3")
        bindButton(binding.btn44, "+")

        bindButton(binding.btn52, "0")
        bindButton(binding.btn53, ".")
        bindButton(binding.btn11, "%")

        binding.EditTextId.setOnKeyListener { v, keyCode, event ->
            if (event.action == android.view.KeyEvent.ACTION_DOWN &&
                keyCode == android.view.KeyEvent.KEYCODE_ENTER
            )
            {
                val expression = binding.EditTextId.text.toString()
                try
                {
                    val result = calculate(expression)
                    binding.EditTextId.setText(result.toString())
                    binding.EditTextId.setSelection(binding.EditTextId.text.length)
                } catch (e: Exception)
                {
                    binding.EditTextId.setText("Error")
                    binding.EditTextId.setSelection(binding.EditTextId.text.length)
                }
                true
            }
            else
            {
                false
            }
        }

        binding.btn12.setOnClickListener {
            binding.EditTextId.setText("")
        }

        binding.btn13.setOnClickListener {
            val current = binding.EditTextId.text.toString()
            if (current.isNotEmpty())
            {
                binding.EditTextId.setText(current.dropLast(1))
                binding.EditTextId.setSelection(binding.EditTextId.text.length)
            }
        }

        binding.btn51.setOnClickListener {
            val expr = binding.EditTextId.text.toString()

            // Regex to find the last number, optionally inside (-...)
            val regex = Regex("""(\(-?\d+\)|-?\d+)$""")
            val match = regex.find(expr)

            if (match != null) {
                val lastPart = match.value
                val toggled = if (lastPart.startsWith("(-") && lastPart.endsWith(")")) {
                    lastPart.substring(2, lastPart.length - 1)
                }
                else if (lastPart.startsWith("-"))
                {
                    lastPart.removePrefix("-")
                }
                else
                {
                    "(-$lastPart)"
                }

                val newExpr = expr.removeRange(match.range) + toggled
                binding.EditTextId.setText(newExpr)
                binding.EditTextId.setSelection(newExpr.length)
            }
        }


        binding.btn54.setOnClickListener {
            val expression = binding.EditTextId.text.toString()
                .replace("÷", "/")
                .replace("×", "*")

            if (expression.isEmpty()) {
                binding.EditTextId.setText("Error")
                return@setOnClickListener
            }

            try {
                val result = calculate(expression)
                val formattedResult = if (result == result.toInt().toDouble())
                    result.toInt().toString()
                else
                    result.toString()

                val fullExpression = "$expression = $formattedResult"
                binding.EditTextId.setText(fullExpression)
                binding.EditTextId.setSelection(fullExpression.length)

            }
            catch (e: Exception)
            {
                val fullError = if (expression.matches(Regex("[0-9+\\-*/.]+")))
                {
                    "$expression = Error"
                } 
                else
                {
                    "Error"
                }

                binding.EditTextId.setText(fullError)
                binding.EditTextId.setSelection(fullError.length)
            }
        }
    }
}
