package christmas.christmasjavafxkotlin

import javafx.animation.AnimationTimer
import javafx.application.Application
import javafx.geometry.Insets
import javafx.geometry.Pos
import javafx.scene.Scene
import javafx.scene.canvas.Canvas
import javafx.scene.canvas.GraphicsContext
import javafx.scene.control.Button
import javafx.scene.effect.DropShadow
import javafx.scene.input.KeyCode
import javafx.scene.layout.HBox
import javafx.scene.layout.StackPane
import javafx.scene.paint.Color
import javafx.scene.paint.CycleMethod
import javafx.scene.paint.LinearGradient
import javafx.scene.paint.RadialGradient
import javafx.scene.paint.Stop
import javafx.scene.text.Font
import javafx.scene.text.FontWeight
import javafx.scene.text.TextAlignment
import javafx.stage.Stage
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin
import kotlin.random.Random

/**
 * Merry Christmas 2026: a self-contained JavaFX/Kotlin animated greeting.
 *
 * No image files, CSS files, external APIs, or extra animation libraries.
 * JavaFX is the only graphical dependency (resolved by Gradle).
 *
 * Controls: New Wish (N), Pause Snow (SPACE), Full Screen (F / ESC).
 */
class ChristmasApp : Application() {

    private val random = Random(2026)
    private val baseWidth = 1080.0
    private val baseHeight = 720.0

    private data class Snowflake(
        var x: Double,
        var y: Double,
        val radius: Double,
        val speed: Double,
        val sway: Double,
        val offset: Double
    )

    private data class SkyStar(
        val x: Double,
        val y: Double,
        val radius: Double,
        val phase: Double
    )

    private val snow = MutableList(160) {
        Snowflake(
            x = random.nextDouble(0.0, baseWidth),
            y = random.nextDouble(0.0, baseHeight),
            radius = random.nextDouble(1.0, 3.8),
            speed = random.nextDouble(22.0, 82.0),
            sway = random.nextDouble(5.0, 23.0),
            offset = random.nextDouble(0.0, 2 * PI)
        )
    }

    private val skyStars = List(48) {
        SkyStar(
            x = random.nextDouble(30.0, 1060.0),
            y = random.nextDouble(20.0, 455.0),
            radius = random.nextDouble(0.7, 2.2),
            phase = random.nextDouble(0.0, 2 * PI)
        )
    }

    private val wishes = listOf(
        listOf("Wishing you joy, peace and wonderful memories", "throughout this beautiful Christmas season."),
        listOf("May every glowing light remind you", "how much happiness you bring to the world."),
        listOf("Here is to warm hearts, kind moments,", "and a bright new year filled with hope."),
        listOf("May the magic of Christmas make", "all your dreams feel a little closer."),
        listOf("Sending sparkling smiles, cozy wishes,", "and a season filled with love!")
    )

    private var wishIndex = 0
    private var snowPaused = false
    private var burstTime = 0.0
    private var clock = 0.0

    override fun start(stage: Stage) {
        val canvas = Canvas(baseWidth, baseHeight)
        val root = StackPane(canvas)
        root.style = "-fx-background-color: #07132b;"

        canvas.widthProperty().bind(root.widthProperty())
        canvas.heightProperty().bind(root.heightProperty())

        val nextWish = styledButton("✦  NEW WISH")
        val pauseSnow = styledButton("❄  PAUSE SNOW")
        val fullscreen = styledButton("⛶  FULL SCREEN")

        fun changeWish() {
            wishIndex = (wishIndex + 1) % wishes.size
            burstTime = 1.15
        }

        fun toggleSnow() {
            snowPaused = !snowPaused
            pauseSnow.text = if (snowPaused) "❄  RESUME SNOW" else "❄  PAUSE SNOW"
        }

        nextWish.setOnAction { changeWish() }
        pauseSnow.setOnAction { toggleSnow() }
        fullscreen.setOnAction { stage.isFullScreen = !stage.isFullScreen }

        val buttons = HBox(14.0, nextWish, pauseSnow, fullscreen)
        buttons.alignment = Pos.CENTER
        buttons.padding = Insets(14.0)
        StackPane.setAlignment(buttons, Pos.BOTTOM_CENTER)
        StackPane.setMargin(buttons, Insets(0.0, 0.0, 15.0, 0.0))
        root.children.add(buttons)

        val scene = Scene(root, baseWidth, baseHeight)
        scene.setOnKeyPressed { event ->
            when (event.code) {
                KeyCode.N -> changeWish()
                KeyCode.SPACE -> toggleSnow()
                KeyCode.F -> stage.isFullScreen = !stage.isFullScreen
                else -> Unit
            }
        }

        stage.title = "Merry Christmas 2026 | Kotlin + JavaFX"
        stage.scene = scene
        stage.minWidth = 860.0
        stage.minHeight = 610.0
        stage.fullScreenExitHint = "Press ESC to leave full screen"
        stage.show()

        object : AnimationTimer() {
            private var lastTime = 0L

            override fun handle(now: Long) {
                val dt = if (lastTime == 0L) 1.0 / 60.0
                else ((now - lastTime) / 1_000_000_000.0).coerceIn(0.0, 0.05)
                lastTime = now
                clock += dt
                burstTime = max(0.0, burstTime - dt)

                if (!snowPaused) {
                    snow.forEach { flake ->
                        flake.y += flake.speed * dt
                        flake.x += sin(clock * 1.15 + flake.offset) * flake.sway * dt
                        if (flake.y > baseHeight + 10) {
                            flake.y = -10.0
                            flake.x = random.nextDouble(0.0, baseWidth)
                        }
                        if (flake.x < -12) flake.x = baseWidth + 10
                        if (flake.x > baseWidth + 12) flake.x = -10.0
                    }
                }
                drawFrame(canvas.graphicsContext2D, canvas.width, canvas.height)
            }
        }.start()
    }

    private fun styledButton(text: String): Button = Button(text).apply {
        isFocusTraversable = false
        style = """
            -fx-background-color: rgba(15, 44, 75, 0.86);
            -fx-background-radius: 22;
            -fx-border-color: rgba(189, 226, 249, 0.45);
            -fx-border-radius: 22;
            -fx-border-width: 1;
            -fx-text-fill: #F7FDFF;
            -fx-font-size: 13px;
            -fx-font-weight: bold;
            -fx-padding: 12 23 12 23;
            -fx-cursor: hand;
        """.trimIndent()
        setOnMouseEntered { opacity = 0.75 }
        setOnMouseExited { opacity = 1.0 }
    }

    private fun drawFrame(g: GraphicsContext, actualW: Double, actualH: Double) {
        if (actualW <= 0.0 || actualH <= 0.0) return
        g.clearRect(0.0, 0.0, actualW, actualH)
        g.save()
        g.scale(actualW / baseWidth, actualH / baseHeight)

        drawNightSky(g)
        drawMoon(g)
        drawSkyStars(g)
        drawHills(g)
        drawTree(g)
        drawGifts(g)
        drawGreeting(g)
        drawSnow(g)
        if (burstTime > 0) drawBurst(g)

        g.restore()
    }

    private fun drawNightSky(g: GraphicsContext) {
        g.fill = LinearGradient(
            0.0, 0.0, 0.0, baseHeight, false, CycleMethod.NO_CYCLE,
            Stop(0.0, Color.web("#060D28")),
            Stop(0.48, Color.web("#112B51")),
            Stop(1.0, Color.web("#24506B"))
        )
        g.fillRect(0.0, 0.0, baseWidth, baseHeight)

        g.fill = RadialGradient(
            0.0, 0.0, 785.0, 320.0, 390.0, false,
            CycleMethod.NO_CYCLE,
            Stop(0.0, Color.rgb(63, 139, 151, 0.30)),
            Stop(1.0, Color.TRANSPARENT)
        )
        g.fillOval(390.0, -70.0, 780.0, 780.0)
    }

    private fun drawMoon(g: GraphicsContext) {
        g.fill = Color.rgb(246, 239, 218, 0.10)
        g.fillOval(84.0, 61.0, 138.0, 138.0)
        g.fill = Color.rgb(255, 247, 215, 0.16)
        g.fillOval(101.0, 78.0, 104.0, 104.0)
        g.fill = Color.web("#FFF1C6")
        g.fillOval(119.0, 96.0, 68.0, 68.0)
    }

    private fun drawSkyStars(g: GraphicsContext) {
        skyStars.forEach { s ->
            val shimmer = 0.38 + 0.62 * (0.5 + 0.5 * sin(clock * 2.1 + s.phase))
            g.fill = Color.rgb(240, 251, 255, shimmer)
            g.fillOval(s.x, s.y, s.radius * 2, s.radius * 2)
        }
        // Four-point festive sparkles.
        drawSparkle(g, 318.0, 92.0, 11.0, clock)
        drawSparkle(g, 556.0, 138.0, 8.0, clock + 1.0)
        drawSparkle(g, 1003.0, 117.0, 12.0, clock + 2.0)
    }

    private fun drawSparkle(g: GraphicsContext, x: Double, y: Double, r: Double, phase: Double) {
        val f = 0.7 + 0.3 * sin(phase * 2.0)
        g.stroke = Color.rgb(252, 240, 193, f)
        g.lineWidth = 1.8
        g.strokeLine(x - r, y, x + r, y)
        g.strokeLine(x, y - r, x, y + r)
    }

    private fun drawHills(g: GraphicsContext) {
        g.fill = Color.rgb(230, 246, 249, 0.30)
        g.fillOval(-115.0, 548.0, 670.0, 238.0)
        g.fillOval(440.0, 530.0, 850.0, 250.0)
        g.fill = Color.rgb(245, 252, 252, 0.87)
        g.fillOval(-130.0, 593.0, 790.0, 239.0)
        g.fillOval(340.0, 582.0, 860.0, 220.0)
    }

    private fun drawTree(g: GraphicsContext) {
        val swing = sin(clock * 1.3) * 0.8

        // Soft background halo.
        g.fill = RadialGradient(
            0.0, 0.0, 780.0, 370.0, 260.0, false,
            CycleMethod.NO_CYCLE,
            Stop(0.0, Color.rgb(255, 201, 82, 0.16)),
            Stop(1.0, Color.TRANSPARENT)
        )
        g.fillOval(520.0, 110.0, 520.0, 520.0)

        // Trunk, then layered boughs.
        g.fill = Color.web("#69412E")
        g.fillRoundRect(751.0, 453.0, 46.0, 134.0, 13.0, 13.0)
        triangle(g, 774.0 + swing, 173.0, 634.0, 330.0, 918.0, 330.0, "#176449")
        triangle(g, 774.0 + swing, 232.0, 590.0, 410.0, 959.0, 410.0, "#0C6045")
        triangle(g, 774.0 + swing, 293.0, 552.0, 488.0, 997.0, 488.0, "#09553F")

        // A few subtle snowy branch tips.
        g.stroke = Color.rgb(203, 242, 226, 0.50)
        g.lineWidth = 3.0
        g.strokeLine(683.0, 274.0, 770.0, 177.0)
        g.strokeLine(636.0, 366.0, 689.0, 315.0)
        g.strokeLine(598.0, 450.0, 651.0, 403.0)

        // Winding golden garlands.
        g.stroke = Color.web("#F2C76F")
        g.lineWidth = 4.0
        g.beginPath()
        g.moveTo(692.0, 284.0)
        g.bezierCurveTo(744.0, 325.0, 810.0, 328.0, 873.0, 287.0)
        g.stroke()
        g.beginPath()
        g.moveTo(627.0, 378.0)
        g.bezierCurveTo(721.0, 429.0, 830.0, 427.0, 928.0, 371.0)
        g.stroke()
        g.beginPath()
        g.moveTo(576.0, 463.0)
        g.bezierCurveTo(700.0, 523.0, 850.0, 517.0, 966.0, 454.0)
        g.stroke()

        val ornamentCoords = listOf(
            773.0 to 265.0, 734.0 to 307.0, 809.0 to 313.0,
            675.0 to 368.0, 768.0 to 380.0, 862.0 to 372.0,
            634.0 to 446.0, 704.0 to 459.0, 803.0 to 455.0,
            889.0 to 448.0, 947.0 to 474.0
        )
        val colors = listOf("#FF5D6C", "#FCE283", "#8FE8F8", "#DF93FF")
        ornamentCoords.forEachIndexed { index, p ->
            val pulse = 0.73 + 0.27 * sin(clock * 3.0 + index * 1.7)
            val fill = Color.web(colors[index % colors.size])
            g.fill = Color.color(fill.red, fill.green, fill.blue, 0.18 * pulse)
            g.fillOval(p.first - 13, p.second - 13, 30.0, 30.0)
            g.fill = Color.color(fill.red, fill.green, fill.blue, pulse)
            g.fillOval(p.first - 5, p.second - 5, 12.0, 12.0)
        }

        // Golden topper with a restrained JavaFX glow effect.
        g.setEffect(DropShadow(30.0, Color.web("#FFD36B")))
        star(g, 774.0, 167.0, 26.0, 11.0, Color.web("#FFE493"))
        g.setEffect(null)
    }

    private fun triangle(
        g: GraphicsContext,
        tipX: Double, tipY: Double,
        leftX: Double, bottomY: Double,
        rightX: Double, rightY: Double,
        color: String
    ) {
        g.fill = Color.web(color)
        g.fillPolygon(
            doubleArrayOf(tipX, leftX, rightX),
            doubleArrayOf(tipY, bottomY, rightY), 3
        )
    }

    private fun star(g: GraphicsContext, cx: Double, cy: Double, outer: Double, inner: Double, fill: Color) {
        val xs = DoubleArray(10)
        val ys = DoubleArray(10)
        for (i in 0 until 10) {
            val a = -PI / 2.0 + i * PI / 5.0
            val r = if (i % 2 == 0) outer else inner
            xs[i] = cx + cos(a) * r
            ys[i] = cy + sin(a) * r
        }
        g.fill = fill
        g.fillPolygon(xs, ys, 10)
    }

    private fun drawGifts(g: GraphicsContext) {
        gift(g, 607.0, 550.0, 94.0, 62.0, "#E34C62", "#FFE5A9")
        gift(g, 701.0, 562.0, 73.0, 47.0, "#69B6D1", "#FFE7A0")
        gift(g, 865.0, 546.0, 108.0, 65.0, "#A279CF", "#FBE5A0")
    }

    private fun gift(
        g: GraphicsContext, x: Double, y: Double, w: Double, h: Double,
        boxColor: String, ribbonColor: String
    ) {
        g.fill = Color.web(boxColor)
        g.fillRoundRect(x, y, w, h, 7.0, 7.0)
        g.fill = Color.web(ribbonColor)
        g.fillRect(x + w * 0.43, y, w * 0.14, h)
        g.fillRect(x, y + h * 0.30, w, h * 0.17)
        g.stroke = Color.web(ribbonColor)
        g.lineWidth = 4.0
        g.strokeOval(x + w / 2 - 20, y - 16, 20.0, 14.0)
        g.strokeOval(x + w / 2, y - 16, 20.0, 14.0)
    }

    private fun drawGreeting(g: GraphicsContext) {
        g.textAlign = TextAlignment.LEFT
        g.fill = Color.web("#9BD6DB")
        g.font = Font.font("Arial", FontWeight.BOLD, 18.0)
        g.fillText("✦ A LITTLE HOLIDAY MAGIC ✦", 76.0, 229.0)

        g.setEffect(DropShadow(15.0, Color.rgb(255, 218, 147, 0.28)))
        g.font = Font.font("Georgia", FontWeight.BOLD, 69.0)
        g.fill = Color.web("#FFF5DE")
        g.fillText("MERRY", 73.0, 309.0)
        g.fillText("CHRISTMAS", 73.0, 390.0)
        g.setEffect(null)

        g.fill = Color.web("#F6CB80")
        g.font = Font.font("Arial", FontWeight.BOLD, 31.0)
        g.fillText("2  0  2  6", 81.0, 445.0)

        g.stroke = Color.rgb(251, 228, 166, 0.5)
        g.lineWidth = 1.3
        g.strokeLine(80.0, 469.0, 482.0, 469.0)

        g.font = Font.font("Arial", FontWeight.NORMAL, 18.0)
        g.fill = Color.web("#DFEDF0")
        val wish = wishes[wishIndex]
        g.fillText(wish[0], 80.0, 511.0)
        g.fillText(wish[1], 80.0, 539.0)

        g.font = Font.font("Arial", FontWeight.BOLD, 13.0)
        g.fill = Color.rgb(18, 60, 75, 0.90)
        g.fillText("MADE WITH KOTLIN + JAVAFX  •  PRESS N FOR A NEW WISH", 80.0, 609.0)
    }

    private fun drawSnow(g: GraphicsContext) {
        snow.forEach { flake ->
            val alpha = (0.4 + flake.radius * 0.13).coerceAtMost(0.91)
            g.fill = Color.rgb(248, 252, 255, alpha)
            g.fillOval(flake.x, flake.y, flake.radius * 2, flake.radius * 2)
        }
    }

    private fun drawBurst(g: GraphicsContext) {
        val progress = 1.0 - burstTime / 1.15
        val opacity = (1.0 - progress).coerceIn(0.0, 1.0)
        for (i in 0 until 30) {
            val angle = (2 * PI * i / 30.0) + i * 0.13
            val reach = 20.0 + progress * (85.0 + (i % 7) * 15.0)
            val x = 278.0 + cos(angle) * reach
            val y = 400.0 + sin(angle) * reach * 0.65
            g.fill = when (i % 3) {
                0 -> Color.rgb(255, 232, 157, opacity)
                1 -> Color.rgb(141, 229, 239, opacity)
                else -> Color.rgb(255, 153, 182, opacity)
            }
            g.fillOval(x, y, 4.0 + (i % 3), 4.0 + (i % 3))
        }
    }
}

/** Gradle entry point, compatible with the IntelliJ JavaFX project wizard. */
object ChristmasLauncher {
    @JvmStatic
    fun main(args: Array<String>) {
        Application.launch(ChristmasApp::class.java, *args)
    }
}