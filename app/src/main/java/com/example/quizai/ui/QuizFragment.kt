package com.example.quizai.ui

import android.os.Bundle
import android.os.CountDownTimer
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.example.quizai.R
import com.example.quizai.model.Question
import com.google.android.material.button.MaterialButton

class QuizFragment : Fragment() {

    private lateinit var tvQuestion: TextView
    private lateinit var radioGroup: RadioGroup
    private lateinit var rb1: RadioButton
    private lateinit var rb2: RadioButton
    private lateinit var rb3: RadioButton
    private lateinit var rb4: RadioButton
    private lateinit var btnNext: MaterialButton
    private lateinit var btnSubmit: MaterialButton
    private lateinit var tvTimer: TextView
    private lateinit var progressTimer: ProgressBar
    private lateinit var btnRepeat: Button
    private lateinit var btnAllTopics: Button

    private var questionList = listOf<Question>()
    private var currentIndex = 0
    private var score = 0
    private var currentOptions: List<Pair<String, Boolean>> = emptyList()
    private var timer: CountDownTimer? = null
    private val questionTimeMillis: Long = 15000

    private val args: QuizFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_quiz, container, false)

        // Initialize views
        tvQuestion = view.findViewById(R.id.questionText)
        radioGroup = view.findViewById(R.id.optionsGroup)
        rb1 = view.findViewById(R.id.rb1)
        rb2 = view.findViewById(R.id.rb2)
        rb3 = view.findViewById(R.id.rb3)
        rb4 = view.findViewById(R.id.rb4)
        btnNext = view.findViewById(R.id.nextButton)
        btnSubmit = view.findViewById(R.id.btnSubmit)
        tvTimer = view.findViewById(R.id.tvTimer)
        progressTimer = view.findViewById(R.id.progressTimer)
        btnRepeat = view.findViewById(R.id.btnRepeat)
        btnAllTopics = view.findViewById(R.id.btnAllTopics)

        val topic = args.topic
        val difficulty = args.difficulty

        // Prepare questions
        questionList = getQuestionsForTopic(topic)
            .filter { it.difficulty.equals(difficulty, ignoreCase = true) }
            .shuffled()
            .take(5)

        if (questionList.isNotEmpty()) showQuestion()

        // Next button
        btnNext.setOnClickListener {
            timer?.cancel()
            currentIndex++
            if (currentIndex < questionList.size) showQuestion()
            else endQuiz(topic, difficulty)
        }

        // Submit answer
        btnSubmit.setOnClickListener {
            checkAnswer()
            btnSubmit.isEnabled = false
        }

        // Repeat quiz
        btnRepeat.setOnClickListener {
            score = 0
            currentIndex = 0
            btnRepeat.visibility = View.GONE
            btnAllTopics.visibility = View.GONE
            btnNext.visibility = View.VISIBLE
            btnSubmit.visibility = View.VISIBLE
            radioGroup.visibility = View.VISIBLE
            tvTimer.visibility = View.VISIBLE
            progressTimer.visibility = View.VISIBLE
            showQuestion()
        }

        // Go back to all topics
        btnAllTopics.setOnClickListener {
            val action = QuizFragmentDirections.actionQuizFragmentToStartFragment()
            findNavController().navigate(action)
        }

        return view
    }

    private fun showQuestion() {
        val q = questionList[currentIndex]
        tvQuestion.text = q.question

        currentOptions = listOf(
            q.option1 to (q.correctAnswer == 1),
            q.option2 to (q.correctAnswer == 2),
            q.option3 to (q.correctAnswer == 3),
            q.option4 to (q.correctAnswer == 4)
        ).shuffled()

        rb1.text = currentOptions[0].first
        rb2.text = currentOptions[1].first
        rb3.text = currentOptions[2].first
        rb4.text = currentOptions[3].first

        radioGroup.clearCheck()
        btnSubmit.isEnabled = true
        startTimer()
    }

    private fun startTimer() {
        timer?.cancel()
        progressTimer.max = (questionTimeMillis / 1000).toInt()
        progressTimer.progress = progressTimer.max

        timer = object : CountDownTimer(questionTimeMillis, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val secondsLeft = (millisUntilFinished / 1000).toInt()
                tvTimer.text = "Time: ${secondsLeft}s"
                progressTimer.progress = secondsLeft
            }

            override fun onFinish() {
                tvTimer.text = "Time: 0s"
                progressTimer.progress = 0
                Toast.makeText(requireContext(), "Time's up!", Toast.LENGTH_SHORT).show()
                currentIndex++
                if (currentIndex < questionList.size) showQuestion()
                else endQuiz(args.topic, args.difficulty)
            }
        }.start()
    }

    private fun checkAnswer() {
        val selectedId = radioGroup.checkedRadioButtonId
        if (selectedId != -1) {
            val selectedIndex = when (selectedId) {
                R.id.rb1 -> 0
                R.id.rb2 -> 1
                R.id.rb3 -> 2
                R.id.rb4 -> 3
                else -> -1
            }
            if (selectedIndex != -1 && currentOptions[selectedIndex].second) score++
        }
    }

    private fun endQuiz(topic: String, difficulty: String) {
        timer?.cancel()
        radioGroup.visibility = View.GONE
        btnNext.visibility = View.GONE
        btnSubmit.visibility = View.GONE
        tvTimer.visibility = View.GONE
        progressTimer.visibility = View.GONE
        btnRepeat.visibility = View.VISIBLE
        btnAllTopics.visibility = View.VISIBLE

        // Navigate to ResultFragment with score, totalQuestions, topic, difficulty
        val action = QuizFragmentDirections.actionQuizFragmentToResultFragment(
            score = score,
            totalQuestions = questionList.size,
            topic = topic,
            difficulty = difficulty
        )
        findNavController().navigate(action)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        timer?.cancel()
    }

    private fun getQuestionsForTopic(topic: String): List<Question> {
        return when (topic) {
            "Science" -> listOf(
                Question("H2O is?", "Oxygen", "Hydrogen", "Water", "Helium", 3, "easy"),
                Question("Sun is a?", "Planet", "Star", "Moon", "Comet", 2, "easy"),
                Question("Earth revolves around?", "Moon", "Sun", "Mars", "Venus", 2, "easy"),
                Question("Light travels at?", "300k km/s", "150k km/s", "1000 km/s", "10k km/s", 1, "easy"),
                Question("Humans breathe?", "Oxygen", "Carbon Dioxide", "Nitrogen", "Hydrogen", 1, "easy"),
                Question("Gravity discovered by?", "Newton", "Einstein", "Tesla", "Galileo", 1, "medium"),
                Question("Speed of light?", "300k km/s", "150k km/s", "1000 km/s", "10k km/s", 1, "medium"),
                Question("Which planet is Red?", "Venus", "Mars", "Jupiter", "Saturn", 2, "medium"),
                Question("Atomic number of Carbon?", "6", "12", "14", "8", 1, "medium"),
                Question("Water boiling point?", "100°C", "90°C", "80°C", "70°C", 1, "medium"),
                Question("Smallest particle of an element?", "Molecule", "Atom", "Proton", "Electron", 2, "hard"),
                Question("DNA stands for?", "Deoxyribonucleic Acid", "Dynamic Nucleic Acid", "Deoxy Nitrogen Acid", "None", 1, "hard"),
                Question("Einstein’s equation?", "E=mc²", "F=ma", "V=IR", "pV=nRT", 1, "hard"),
                Question("Quantum of light?", "Photon", "Electron", "Neutron", "Proton", 1, "hard"),
                Question("Speed of gravity?", "Infinite", "300k km/s", "150k km/s", "Unknown", 1, "hard")
            )
            "Math" -> listOf(
                Question("2+2=?", "3", "4", "5", "6", 2, "easy"),
                Question("Square root of 16?", "2", "4", "8", "6", 2, "easy"),
                Question("12/3=?", "4", "3", "6", "5", 1, "easy"),
                Question("5-2=?", "2", "3", "4", "1", 2, "easy"),
                Question("7+1=?", "8", "9", "6", "10", 1, "easy"),
                Question("5*6=?", "30", "25", "35", "40", 1, "medium"),
                Question("Area of circle r=3?", "28.27", "18.84", "9.42", "12.56", 1, "medium"),
                Question("15% of 200?", "25", "20", "30", "35", 3, "medium"),
                Question("Square root of 81?", "9", "8", "7", "6", 1, "medium"),
                Question("12*12=?", "144", "124", "132", "142", 1, "medium"),
                Question("Derivative of x²?", "2x", "x", "x²", "1", 1, "hard"),
                Question("Integral of 1/x?", "log(x)", "x²/2", "1/x²", "x", 1, "hard"),
                Question("7 factorial?", "5040", "720", "120", "362880", 1, "hard"),
                Question("x^3 derivative?", "3x²", "x²", "3x", "x³", 1, "hard"),
                Question("Limit of (1+1/n)^n?", "e", "1", "0", "∞", 1, "hard")
            )
            "History" -> listOf(
                Question("Who discovered America?", "Columbus", "Einstein", "Newton", "Tesla", 1, "easy"),
                Question("First US President?", "Lincoln", "Washington", "Adams", "Jefferson", 2, "easy"),
                Question("Pyramids located?", "Mexico", "Egypt", "India", "Greece", 2, "easy"),
                Question("Stonehenge located?", "UK", "USA", "France", "Germany", 1, "easy"),
                Question("WW1 started?", "1914", "1918", "1939", "1945", 1, "easy"),
                Question("WW2 ended?", "1945", "1940", "1939", "1950", 1, "medium"),
                Question("Iron Lady?", "Indira Gandhi", "Margaret Thatcher", "Golda Meir", "Queen Victoria", 2, "medium"),
                Question("French Revolution began?", "1789", "1800", "1765", "1850", 1, "medium"),
                Question("Russian Revolution?", "1917", "1905", "1920", "1930", 1, "medium"),
                Question("Cold War started?", "1947", "1939", "1950", "1960", 1, "medium"),
                Question("Who wrote 'The Republic'?", "Plato", "Aristotle", "Socrates", "Cicero", 1, "hard"),
                Question("Battle of Waterloo?", "1815", "1800", "1820", "1799", 1, "hard"),
                Question("Last Roman Emperor?", "Augustus", "Romulus Augustulus", "Nero", "Constantine", 2, "hard"),
                Question("Magna Carta signed?", "1215", "1210", "120", "1220", 1, "hard"),
                Question("Fall of Constantinople?", "1453", "1492", "1400", "1500", 1, "hard")
            )
            "Geography" -> listOf(
                Question("Largest continent?", "Asia", "Africa", "Europe", "Antarctica", 1, "easy"),
                Question("Capital of France?", "Paris", "Berlin", "Rome", "Madrid", 1, "easy"),
                Question("Largest ocean?", "Pacific", "Atlantic", "Indian", "Arctic", 1, "easy"),
                Question("Tallest mountain?", "Everest", "K2", "Kangchenjunga", "Makalu", 1, "easy"),
                Question("Longest river?", "Nile", "Amazon", "Yangtze", "Mississippi", 1, "easy"),
                Question("Longest river?", "Nile", "Amazon", "Yangtze", "Mississippi", 1, "medium"),
                Question("Highest mountain?", "Everest", "K2", "Kangchenjunga", "Makalu", 1, "medium"),
                Question("Sahara Desert is in?", "India", "Australia", "Africa", "USA", 3, "medium"),
                Question("Capital of Canada?", "Ottawa", "Toronto", "Vancouver", "Montreal", 1, "medium"),
                Question("Largest desert?", "Sahara", "Gobi", "Kalahari", "Mojave", 1, "medium"),
                Question("Most time zones country?", "Russia", "USA", "France", "China", 1, "hard"),
                Question("Lake Baikal location?", "Russia", "Canada", "China", "Mongolia", 1, "hard"),
                Question("Capital of Mongolia?", "Ulaanbaatar", "Astana", "Tashkent", "Kabul", 1, "hard"),
                Question("Deepest ocean?", "Pacific", "Atlantic", "Indian", "Arctic", 1, "hard"),
                Question("Highest waterfall?", "Angel Falls", "Niagara", "Victoria", "Iguazu", 1, "hard")
            )
            "Movies" -> listOf(
                Question("Iron Man played by?", "Chris Evans", "RDJ", "Mark Ruffalo", "Chris Hemsworth", 2, "easy"),
                Question("Director of Titanic?", "James Cameron", "Spielberg", "Nolan", "Scorsese", 1, "easy"),
                Question("First Harry Potter movie?", "Philosopher's Stone", "Chamber", "Prisoner", "Goblet", 1, "easy"),
                Question("Famous wizard?", "Harry Potter", "Gandalf", "Merlin", "Dumbledore", 1, "easy"),
                Question("Shrek voice actor?", "Mike Myers", "Eddie Murphy", "Cameron Diaz", "Antonio Banderas", 1, "easy"),
                Question("Quote 'May the Force be with you'?", "Star Trek", "Star Wars", "Avengers", "Matrix", 2, "medium"),
                Question("The Dark Knight release?", "2005", "2008", "2010", "2012", 2, "medium"),
                Question("Oscar Best Picture 2020?", "1917", "Parasite", "Joker", "Ford v Ferrari", 2, "medium"),
                Question("Director of Inception?", "Nolan", "Spielberg", "Cameron", "Tarantino", 1, "medium"),
                Question("Famous actor in Joker?", "Joaquin Phoenix", "Heath Ledger", "RDJ", "Chris Evans", 1, "medium"),
                Question("Directed 'Inception'?", "Spielberg", "Nolan", "Cameron", "Tarantino", 2, "hard"),
                Question("First animated feature?", "Snow White", "Pinocchio", "Fantasia", "Bambi", 1, "hard"),
                Question("Highest box office 2023?", "Avatar", "Avengers: Endgame", "Titanic", "Avatar: The Way of Water", 4, "hard"),
                Question("Oscar Best Director 2023?", "Spielberg", "Nolan", "Cameron", "Tarantino", 2, "hard"),
                Question("Longest running film series?", "James Bond", "Harry Potter", "Fast & Furious", "Lord of Rings", 1, "hard")
            )
            else -> emptyList()
        }
    }
}
