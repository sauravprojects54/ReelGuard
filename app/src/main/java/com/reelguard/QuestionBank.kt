package com.reelguard

import kotlin.random.Random

data class Question(
    val text: String,
    val options: List<String>,
    val answerIndex: Int,
    val explanation: String
)

/** Generates fresh aptitude questions every time, so you can't memorise them. */
object QuestionBank {

    fun next(): Question = when (Random.nextInt(9)) {
        0 -> percentage()
        1 -> profit()
        2 -> series()
        3 -> speed()
        4 -> average()
        5 -> simpleInterest()
        6 -> timeAndWork()
        7 -> ratio()
        else -> age()
    }

    // Builds 4 distinct options around the correct number and shuffles them.
    private fun numeric(text: String, correct: Int, explanation: String, prefix: String = "", suffix: String = ""): Question {
        val picks = linkedSetOf(correct)
        val spread = maxOf(2, correct / 8)
        var guard = 0
        while (picks.size < 4 && guard++ < 200) {
            val off = Random.nextInt(1, spread + 3) * (if (Random.nextBoolean()) 1 else -1)
            val v = correct + off
            if (v > 0) picks.add(v)
        }
        var pad = 1
        while (picks.size < 4) picks.add(correct + pad++)
        val shuffled = picks.toList().shuffled()
        return Question(
            text = text,
            options = shuffled.map { "$prefix$it$suffix" },
            answerIndex = shuffled.indexOf(correct),
            explanation = explanation
        )
    }

    private fun percentage(): Question {
        val p = listOf(5, 10, 12, 15, 20, 25, 30, 40, 45, 60, 75).random()
        val n = 200 * Random.nextInt(1, 11)
        val ans = p * n / 100
        return numeric("What is $p% of $n?", ans, "$p/100 × $n = $ans")
    }

    private fun profit(): Question {
        val cp = 100 * Random.nextInt(4, 31)
        val pr = listOf(10, 12, 20, 25, 30).random()
        val sp = cp + cp * pr / 100
        return numeric(
            "An article bought for ₹$cp is sold at a $pr% profit. What is the selling price?",
            sp, "SP = $cp + $pr% of $cp = ₹$sp", prefix = "₹"
        )
    }

    private fun series(): Question {
        val s = Random.nextInt(1, 10)
        val d = Random.nextInt(2, 6)
        val t = IntArray(5)
        t[0] = s
        for (i in 1..4) t[i] = t[i - 1] + d + (i - 1)
        return numeric(
            "Find the next number: ${t[0]}, ${t[1]}, ${t[2]}, ${t[3]}, ?",
            t[4], "The gaps grow by 1 each time: +$d, +${d + 1}, +${d + 2}, +${d + 3}. So the next is ${t[4]}"
        )
    }

    private fun speed(): Question {
        val s = 5 * Random.nextInt(8, 19)
        val t = Random.nextInt(2, 7)
        val d = s * t
        return numeric("A car covers $d km in $t hours. What is its speed in km/h?", s, "Speed = $d ÷ $t = $s km/h", suffix = " km/h")
    }

    private fun average(): Question {
        val a = Random.nextInt(20, 51)
        val f = Random.nextInt(10, 61)
        val sum4 = 5 * a - f
        return numeric(
            "The average of 5 numbers is $a. The sum of four of them is $sum4. What is the fifth number?",
            f, "Total = 5 × $a = ${5 * a}. Fifth = ${5 * a} − $sum4 = $f"
        )
    }

    private fun simpleInterest(): Question {
        val k = Random.nextInt(1, 11)
        val p = 1000 * k
        val r = listOf(5, 6, 8, 10, 12).random()
        val t = Random.nextInt(2, 6)
        val si = p * r * t / 100
        return numeric(
            "Find the simple interest on ₹$p at $r% per year for $t years.",
            si, "SI = P×R×T/100 = $p×$r×$t/100 = ₹$si", prefix = "₹"
        )
    }

    private fun timeAndWork(): Question {
        val sets = listOf(
            Triple(12, 6, 4), Triple(10, 15, 6), Triple(20, 30, 12), Triple(12, 4, 3),
            Triple(18, 9, 6), Triple(24, 8, 6), Triple(40, 10, 8), Triple(30, 15, 10),
            Triple(20, 5, 4), Triple(12, 12, 6)
        )
        val (x, y, ans) = sets.random()
        return numeric(
            "A can finish a job in $x days and B can finish it in $y days. Working together, how many days will they take?",
            ans, "Per day: 1/$x + 1/$y = 1/$ans, so $ans days", suffix = " days"
        )
    }

    private fun ratio(): Question {
        val pairs = listOf(2 to 3, 3 to 5, 4 to 7, 3 to 4, 5 to 8, 2 to 5)
        val (a, b) = pairs.random()
        val k = Random.nextInt(2, 13)
        val sum = (a + b) * k
        return numeric(
            "Two numbers are in the ratio $a:$b and their sum is $sum. What is the larger number?",
            b * k, "Total parts = ${a + b}, one part = $k, larger = $b × $k = ${b * k}"
        )
    }

    private fun age(): Question {
        // father = m × son now, after y years father = n × son
        val sets = listOf(Triple(3, 2, 12), Triple(4, 3, 10), Triple(5, 3, 8), Triple(5, 4, 6), Triple(3, 2, 6))
        val (m, n, y) = sets.random()
        val son = y * (n - 1) / (m - n)
        return numeric(
            "A father is $m times as old as his son. After $y years he will be $n times as old as his son. What is the son's age now?",
            son,
            "Let son = s: ${m}s + $y = $n(s + $y), so s = $son",
            suffix = " years"
        )
    }
}
