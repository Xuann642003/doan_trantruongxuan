package com.example.doan_trantruongxuan

import android.content.Intent
import android.os.Bundle
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.doan_trantruongxuan.SecondActivity
import android.animation.LayoutTransition

class MainActivity : AppCompatActivity() {

    private lateinit var views: List<View>
    private lateinit var txtVertical: TextView
    private lateinit var txtHorizontal: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Set LayoutTransition to the root layout
        val root = findViewById<LinearLayout>(R.id.rootLayout)
        root.layoutTransition = LayoutTransition()

        // Initialize text views
        txtVertical = findViewById(R.id.txtVertical)
        txtHorizontal = findViewById(R.id.txtHorizontal)

        // Initialize views for p1, p2, p3, p4
        views = listOf(
            findViewById(R.id.p1),
            findViewById(R.id.p2),
            findViewById(R.id.p3),
            findViewById(R.id.p4)
        )

        // Gesture detection for each view
        views.forEach { view ->
            val detector = GestureDetector(
                this,
                object : GestureDetector.SimpleOnGestureListener() {
                    // Handle single tap
                    override fun onSingleTapConfirmed(e: MotionEvent): Boolean {
                        expand(view)
                        return true
                    }

                    // Handle double tap
                    override fun onDoubleTap(e: MotionEvent): Boolean {
                        // Check if the double tap is on p1, and launch SecondActivity
                        if (view.id == R.id.p1) {
                            val intent = Intent(this@MainActivity, NoteActivity::class.java)
                            startActivity(intent)
                        }
                        return true
                    }
                }
            )

            // Set OnTouchListener for each view to detect gestures
            view.setOnTouchListener { _, event ->
                detector.onTouchEvent(event)
                true
            }
        }
    }

    // Expand the selected view and adjust the layout
    private fun expand(selected: View) {
        views.forEach { view ->
            val params = view.layoutParams as LinearLayout.LayoutParams

            // Expand selected view (p1)
            if (view == selected) {
                params.weight = 7f

                if (view.id == R.id.p1) {
                    txtVertical.visibility = View.GONE
                    txtHorizontal.visibility = View.VISIBLE
                }
            } else {
                params.weight = 1f

                // Shrink other views
                if (view.id == R.id.p1) {
                    txtVertical.visibility = View.VISIBLE
                    txtHorizontal.visibility = View.GONE
                }
            }

            view.layoutParams = params
        }
    }
}
