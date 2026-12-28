package com.kidzquiz.app.content

import com.kidzquiz.app.model.Question
import kotlin.random.Random

/** Makes math questions. Each tier has several templates, so replays are different. */
class MathGenerator(private val random: Random) {

    fun generate(tier: Int): Question.Choice = templates(tier).random(random)()

    private fun templates(tier: Int): List<() -> Question.Choice> = when (tier) {
        1 -> listOf({ add(1, 9) }, { subtract(2, 10) }, { countStory(5) }, { nextNumber(1, 15) })
        2 -> listOf({ add(5, 15) }, { subtract(8, 20) }, { countStory(9) }, { giveAwayStory(20) }, { skipCount(listOf(2, 5, 10)) }, ::shapeSides)
        3 -> listOf({ add(15, 50) }, { subtract(20, 99) }, { giveAwayStory(60) }, { missingAddend(50) }, ::shapeSides, { skipCount(listOf(3, 4)) })
        4 -> listOf({ times(2, 5) }, { add(60, 300) }, { subtract(100, 400) }, { packsStory(2, 5) }, ::changeFromShop, ::hoursLater)
        5 -> listOf({ times(3, 10) }, { divide(2, 10) }, { shareStory(2, 6) }, { packsStory(4, 9) }, ::changeFromShop, ::minutesLater)
        6 -> listOf({ times(6, 12) }, { divide(6, 12) }, ::twoStepStory, ::perimeter, ::minutesLater, ::remainder)
        7 -> listOf(::fractionOf, ::rectangleArea, ::orderOfOperations, ::twoStepStory, ::decimalAdd, ::twoDigitTimes)
        8 -> listOf(::fractionAdd, ::percentOf, ::brackets, ::decimalAdd, ::decimalSubtract, ::missingSide)
        else -> listOf(::fractionOfHard, ::percentOff, ::brackets, ::average, ::fractionUnlike, ::decimalTimes, ::missingSide)
    }

    private fun n(from: Int, to: Int) = random.nextInt(from, to + 1)

    // ---- Whole-number templates ----

    private fun add(lo: Int, hi: Int): Question.Choice {
        val a = n(lo, hi); val b = n(lo, hi)
        return whole("$a + $b = ?", a + b, "$a + $b = ${a + b}", a + b - 1, a + b + 1, a + b + 10, a + b - 10)
    }

    private fun subtract(lo: Int, hi: Int): Question.Choice {
        val a = n(lo, hi); val b = n(1, a - 1)
        return whole("$a − $b = ?", a - b, "$a − $b = ${a - b}", a - b + 1, a - b - 1, a - b + 10, a + b)
    }

    private fun nextNumber(lo: Int, hi: Int): Question.Choice {
        val a = n(lo, hi)
        return whole("Which number comes right after $a?", a + 1, "Counting on from $a, the next number is ${a + 1}.", a - 1, a + 2, a)
    }

    private fun skipCount(steps: List<Int>): Question.Choice {
        val step = steps.random(random); val start = step * n(1, 6)
        val next = start + step * 3
        return whole(
            "What comes next?\n$start, ${start + step}, ${start + 2 * step}, …", next,
            "The numbers go up by $step each time.", next + 1, next - 1, next + step,
        )
    }

    private fun countStory(max: Int): Question.Choice {
        val a = n(2, max); val b = n(1, max); val thing = things.random(random)
        return whole(
            "You have $a $thing. You find $b more. How many $thing do you have now?", a + b,
            "Add them together: $a + $b = ${a + b}.", a + b + 1, a + b - 1, a + b + 2,
        )
    }

    private fun giveAwayStory(max: Int): Question.Choice {
        val a = n(8, max); val b = n(2, a - 2); val thing = things.random(random)
        return whole(
            "There are $a $thing. $b are given away. How many are left?", a - b,
            "Take away: $a − $b = ${a - b}.", a + b, a - b + 1, a - b - 1,
        )
    }

    private fun missingAddend(max: Int): Question.Choice {
        val a = n(5, max); val b = n(5, max)
        return whole("$a + ? = ${a + b}", b, "${a + b} − $a = $b", b + 1, b - 1, b + 10, a + b)
    }

    private fun shapeSides(): Question.Choice {
        val (shape, sides) = shapes.random(random)
        return whole("How many sides does $shape have?", sides, "${shape.replaceFirstChar(Char::uppercase)} has $sides sides.", sides + 1, sides - 1, sides + 2)
    }

    private fun times(lo: Int, hi: Int): Question.Choice {
        val a = n(lo, hi); val b = n(2, 10)
        return whole("$a × $b = ?", a * b, "$a × $b = ${a * b}", a * (b + 1), a * (b - 1), a + b, a * b + 1)
    }

    private fun twoDigitTimes(): Question.Choice {
        val a = n(12, 35); val b = n(3, 9)
        return whole(
            "$a × $b = ?", a * b, "${a / 10 * 10} × $b = ${a / 10 * 10 * b}, and ${a % 10} × $b = ${a % 10 * b}. Together that is ${a * b}.",
            a * b + 10, a * b - 10, a * (b + 1), a * b + b,
        )
    }

    private fun divide(lo: Int, hi: Int): Question.Choice {
        val b = n(lo, hi); val q = n(2, 10)
        return whole("${b * q} ÷ $b = ?", q, "$b × $q = ${b * q}, so ${b * q} ÷ $b = $q.", q + 1, q - 1, q + 2, b * q - b)
    }

    private fun remainder(): Question.Choice {
        val b = n(4, 9); val q = n(3, 9); val r = n(1, b - 1); val a = b * q + r
        return whole(
            "$a stickers are shared equally between $b children. How many are left over?", r,
            "$b × $q = ${b * q}, and $a − ${b * q} = $r.", r + 1, q, b - r, r + 2,
        )
    }

    private fun packsStory(lo: Int, hi: Int): Question.Choice {
        val a = n(lo, hi); val b = n(3, 10); val thing = things.random(random)
        return whole(
            "There are $a boxes with $b $thing in each. How many $thing altogether?", a * b,
            "$a × $b = ${a * b}", a + b, a * (b + 1), a * b - 1, a * b + 2,
        )
    }

    private fun shareStory(lo: Int, hi: Int): Question.Choice {
        val b = n(lo, hi); val q = n(2, 10); val thing = things.random(random)
        return whole(
            "${b * q} $thing are shared equally between $b friends. How many does each friend get?", q,
            "${b * q} ÷ $b = $q", q + 1, q - 1, b * q - b, q + 2,
        )
    }

    private fun changeFromShop(): Question.Choice {
        val paid = listOf(20, 50, 100).random(random); val cost = n(3, paid - 2); val item = listOf("toy", "book", "ball", "kite").random(random)
        return whole(
            "A $item costs $cost coins. You pay with $paid coins. How many coins do you get back?", paid - cost,
            "$paid − $cost = ${paid - cost}", paid - cost + 1, paid - cost + 10, paid - cost - 1, paid + cost,
        )
    }

    private fun twoStepStory(): Question.Choice {
        val packs = n(3, 9); val each = n(4, 9); val used = n(2, 11); val total = packs * each
        val thing = things.random(random)
        return whole(
            "You buy $packs packs of $each $thing and give away $used. How many do you have left?", total - used,
            "First $packs × $each = $total. Then $total − $used = ${total - used}.", total, total + used, total - used + 1, total - used - 1,
        )
    }

    private fun perimeter(): Question.Choice {
        val w = n(2, 9); val h = w + n(1, 8)
        return whole(
            "A rectangle is $h cm long and $w cm wide. What is its perimeter in cm?", 2 * (w + h),
            "Add all four sides: $h + $w + $h + $w = ${2 * (w + h)}.", w + h, w * h, 2 * (w + h) + 2,
        )
    }

    private fun rectangleArea(): Question.Choice {
        val w = n(3, 9); val h = w + n(1, 6)
        return whole(
            "A rectangle is $h cm long and $w cm wide. What is its area in square cm?", w * h,
            "Area is length × width: $h × $w = ${w * h}.", 2 * (w + h), w + h, w * h + w,
        )
    }

    private fun missingSide(): Question.Choice {
        val w = n(3, 9); val h = n(5, 12)
        return whole(
            "A rectangle has an area of ${w * h} square cm. It is $w cm wide. How long is it in cm?", h,
            "${w * h} ÷ $w = $h", w * h - w, h + 1, h - 1, h + w,
        )
    }

    private fun orderOfOperations(): Question.Choice {
        val a = n(2, 12); val b = n(2, 9); val c = n(2, 9)
        return whole(
            "$a + $b × $c = ?", a + b * c, "Multiply first: $b × $c = ${b * c}. Then add $a to get ${a + b * c}.",
            (a + b) * c, a + b + c, a + b * c + 1, a * b + c,
        )
    }

    private fun brackets(): Question.Choice {
        val b = n(2, 9); val a = b + n(1, 9); val c = n(3, 9); val d = n(1, 12)
        val v = (a - b) * c + d
        return whole(
            "($a − $b) × $c + $d = ?", v, "Brackets first: $a − $b = ${a - b}. Then × $c = ${(a - b) * c}. Then + $d = $v.",
            (a - b) * (c + d), v + 1, v + c, v - d,
        )
    }

    private fun average(): Question.Choice {
        val mean = n(6, 20); val d = n(1, 5); val e = n(0, 4)
        val nums = listOf(mean - d, mean + d + e, mean - e).shuffled(random)
        return whole(
            "What is the average (mean) of ${nums[0]}, ${nums[1]} and ${nums[2]}?", mean,
            "Add them to get ${mean * 3}, then divide by 3 to get $mean.", mean + 1, mean - 1, mean * 3, mean + 2,
        )
    }

    private fun percentOf(): Question.Choice {
        val p = listOf(10, 20, 25, 50).random(random); val whole = 20 * n(2, 15); val v = whole * p / 100
        return whole("What is $p% of $whole?", v, "$p% means $p out of every 100, so $p% of $whole is $v.", v * 2, v + 10, whole - v, v + 5)
    }

    private fun percentOff(): Question.Choice {
        val p = listOf(10, 20, 25, 50).random(random); val price = 20 * n(2, 15); val off = price * p / 100
        return whole(
            "A game costs $price coins. It is $p% off in a sale. What is the sale price?", price - off,
            "$p% of $price is $off. $price − $off = ${price - off}.", off, price - p, price + off, price - off + 10,
        )
    }

    // ---- Time ----

    private fun hoursLater(): Question.Choice {
        val h = n(1, 7); val add = n(2, 4)
        return choice(
            "It is $h o'clock. What time will it be in $add hours?", "${h + add} o'clock",
            listOf("${h + add + 1} o'clock", "${h + add - 1} o'clock", "$h o'clock"), "$h + $add = ${h + add}",
        )
    }

    private fun minutesLater(): Question.Choice {
        val h = n(1, 10); val m = listOf(10, 15, 20, 30, 40, 45).random(random); val add = listOf(20, 25, 35, 50).random(random)
        fun clock(total: Int) = "${total / 60}:${(total % 60).toString().padStart(2, '0')}"
        val t = h * 60 + m + add
        return choice(
            "A film starts at ${clock(h * 60 + m)} and lasts $add minutes. When does it end?", clock(t),
            listOf(clock(t + 10), clock(t - 5), clock(t + 60), clock(t + 5)),
            "There are 60 minutes in an hour. $add minutes after ${clock(h * 60 + m)} is ${clock(t)}.",
        )
    }

    // ---- Fractions and decimals ----

    private fun fractionOf(): Question.Choice {
        val d = listOf(2, 3, 4, 5).random(random); val q = n(2, 10)
        return whole("What is 1/$d of ${d * q}?", q, "${d * q} ÷ $d = $q", q + 1, d * q - d, q + d, q - 1)
    }

    private fun fractionOfHard(): Question.Choice {
        val d = listOf(3, 4, 5, 8).random(random); val top = n(2, d - 1); val q = n(3, 11)
        return whole(
            "What is $top/$d of ${d * q}?", top * q, "1/$d of ${d * q} is $q. Then $top × $q = ${top * q}.",
            q, top * q + top, d * q - top, top * q + 1,
        )
    }

    private fun fractionAdd(): Question.Choice {
        val d = listOf(5, 7, 9, 11).random(random); val a = n(1, d - 2); val b = n(1, d - 1 - a)
        return choice(
            "$a/$d + $b/$d = ?", "${a + b}/$d",
            // The 1/x-style wrong answers can never equal the answer in value.
            listOf("${a + b}/${2 * d}", "${a + b + 1}/$d", "${a + b}/${d + 1}"),
            "The bottom number stays the same. Add the tops: $a + $b = ${a + b}.",
        )
    }

    private fun fractionUnlike(): Question.Choice {
        // 1/a + 1/b where neither divides the other, so the sum is already in its simplest form.
        val (a, b) = listOf(2 to 3, 2 to 5, 3 to 4, 3 to 5, 4 to 5, 2 to 7).random(random)
        return choice(
            "1/$a + 1/$b = ?", "${a + b}/${a * b}",
            listOf("2/${a + b}", "1/${a * b}", "${a + b + 1}/${a * b}"),
            "Use ${a * b} as the bottom number: $b/${a * b} + $a/${a * b} = ${a + b}/${a * b}.",
        )
    }

    private fun decimalAdd(): Question.Choice {
        val a = n(11, 69); val b = n(11, 69)
        return tenths("${dec(a)} + ${dec(b)} = ?", a + b, "Line up the decimal points: ${dec(a)} + ${dec(b)} = ${dec(a + b)}.")
    }

    private fun decimalSubtract(): Question.Choice {
        val b = n(11, 49); val a = b + n(12, 45)
        return tenths("${dec(a)} − ${dec(b)} = ?", a - b, "Line up the decimal points: ${dec(a)} − ${dec(b)} = ${dec(a - b)}.")
    }

    private fun decimalTimes(): Question.Choice {
        val a = n(12, 45); val b = n(2, 6)
        return tenths("${dec(a)} × $b = ?", a * b, "$a × $b = ${a * b}, then put the decimal point back: ${dec(a * b)}.")
    }

    private fun tenths(prompt: String, value: Int, why: String) =
        choice(prompt, dec(value), listOf(dec(value + 10), dec(value + 1), dec(value - 10), dec(value - 1)).shuffled(random), why)

    private fun dec(tenths: Int) = "${tenths / 10}.${tenths % 10}"

    // ---- Building choices ----

    /** Uses likely mistakes first as wrong choices, then nearby numbers if any clash. */
    private fun whole(prompt: String, answer: Int, why: String, vararg mistakes: Int): Question.Choice {
        val nearby = generateSequence(2) { it + 1 }.map { answer + it }
        val wrong = (mistakes.asSequence() + nearby).filter { it >= 0 && it != answer }.distinct().take(3)
        return choice(prompt, answer.toString(), wrong.map { it.toString() }.toList(), why)
    }

    private fun choice(prompt: String, answer: String, wrong: List<String>, why: String): Question.Choice {
        val three = wrong.distinct().filter { it != answer }.take(3)
        check(three.size == 3) { "Not enough wrong choices for: $prompt" }
        return Question.Choice(prompt, answer, (three + answer).shuffled(random), why)
    }

    private companion object {
        val things = listOf("apples", "marbles", "stickers", "pencils", "shells", "balloons")
        val shapes = listOf("a triangle" to 3, "a square" to 4, "a rectangle" to 4, "a pentagon" to 5, "a hexagon" to 6, "an octagon" to 8)
    }
}
