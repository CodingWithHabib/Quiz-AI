package com.example.quizai.ui

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.addCallback
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.example.quizai.R

class ResultFragment : Fragment() {

    private lateinit var tvScore: TextView
    private lateinit var tvResult: TextView
    private lateinit var btnRepeat: Button
    private lateinit var btnAllTopics: Button
    private lateinit var bgResult: ImageView   // ✅ background image

    // ✅ Safe Args
    private val args: ResultFragmentArgs by navArgs()

    @SuppressLint("SetTextI18n")
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_result, container, false)

        // Initialize views
        tvScore = view.findViewById(R.id.tvScore)
        tvResult = view.findViewById(R.id.tvResult)
        btnRepeat = view.findViewById(R.id.btnRepeat)
        btnAllTopics = view.findViewById(R.id.btnAllTopics)
        bgResult = view.findViewById(R.id.bgResult)  // ✅ reference to background

        // Get arguments from QuizFragment
        val score = args.score
        val totalQuestions = args.totalQuestions
        val topic = args.topic
        val difficulty = args.difficulty

        // ✅ Show score
        tvScore.text = "You scored $score out of $totalQuestions!"

        // ✅ Determine PASS/FAIL (example: pass if >= 50%)
        val passThreshold = totalQuestions / 2
        val resultStatus = if (score >= passThreshold) "PASS" else "FAIL"
        tvResult.text = "Result: $resultStatus"

        // ✅ Change background image according to result
        if (resultStatus == "PASS") {
            bgResult.setImageResource(R.drawable.bg_pass)  // 🎉 success background
        } else {
            bgResult.setImageResource(R.drawable.bg_fail)  // ❌ fail background
        }

        // Repeat quiz
        btnRepeat.setOnClickListener {
            val action = ResultFragmentDirections
                .actionResultFragmentToQuizFragment(topic, difficulty)
            findNavController().navigate(action)
        }

        // Go back to all topics
        btnAllTopics.setOnClickListener {
            val action = ResultFragmentDirections.actionResultFragmentToStartFragment()
            findNavController().navigate(action)
        }

        // ✅ Handle back press → show exit dialog
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner) {
            showExitDialog()
        }

        return view
    }

    // ✅ Exit confirmation dialog
    private fun showExitDialog() {
        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle("Exit App")
        builder.setMessage("Do you want to Exit the App?")
        builder.setCancelable(false)

        builder.setPositiveButton("Exit") { _, _ ->
            requireActivity().finish()  // ✅ Close the app
        }

        builder.setNegativeButton("Cancel") { dialog, _ ->
            dialog.dismiss()
        }

        builder.show()
    }
}
