package com.example.quizai.ui

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.RadioGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.quizai.R
import com.google.android.material.button.MaterialButton

class StartFragment : Fragment() {

    private val topics = listOf("Science", "Math", "History", "Geography", "Movies")

    private lateinit var topicContainer: LinearLayout
    private lateinit var difficultyGroup: RadioGroup
    private lateinit var btnStart: MaterialButton

    private var selectedTopic: String? = null
    private var selectedDifficulty: String = "easy"

    @SuppressLint("MissingInflatedId")
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_start, container, false)

        topicContainer = view.findViewById(R.id.topicContainer)
        difficultyGroup = view.findViewById(R.id.difficultyGroup)
        btnStart = view.findViewById(R.id.btnStartQuiz)

        // Create topic buttons dynamically
        topicContainer.removeAllViews()
        for (topic in topics) {
            val button = MaterialButton(requireContext()).apply {
                text = topic
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(0, 16, 0, 0) }

                setOnClickListener {
                    selectedTopic = topic
                    // Highlight selected button
                    for (i in 0 until topicContainer.childCount) {
                        topicContainer.getChildAt(i).isSelected = false
                    }
                    isSelected = true
                }
            }
            topicContainer.addView(button)
        }

        // Difficulty selection
        difficultyGroup.setOnCheckedChangeListener { _, checkedId ->
            selectedDifficulty = when (checkedId) {
                R.id.rbEasy -> "easy"
                R.id.rbMedium -> "medium"
                R.id.rbHard -> "hard"
                else -> "easy"
            }
        }

        // Start Quiz button
        btnStart.setOnClickListener {
            if (selectedTopic == null) {
                Toast.makeText(requireContext(), "Select a topic first!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val action = StartFragmentDirections.actionStartToQuiz(
                topic = selectedTopic!!,
                difficulty = selectedDifficulty
            )
            findNavController().navigate(action)
        }

        return view
    }
}
