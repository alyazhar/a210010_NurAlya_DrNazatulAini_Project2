package com.example.a210010_nuralya_drnazatulaini_project2.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import android.location.Geocoder
import java.util.Locale
import com.example.a210010_nuralya_drnazatulaini_project2.model.database.PollDatabase
import com.example.a210010_nuralya_drnazatulaini_project2.model.database.PollEntity
import com.example.a210010_nuralya_drnazatulaini_project2.network.WikiApiService
import com.example.a210010_nuralya_drnazatulaini_project2.network.WikiSummary
import com.example.a210010_nuralya_drnazatulaini_project2.repository.FirebaseRepository
import com.example.a210010_nuralya_drnazatulaini_project2.repository.PollRepository
import com.example.a210010_nuralya_drnazatulaini_project2.util.LocationHelper
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PollViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = PollDatabase.getDatabase(application).pollDao()
    private val repository = PollRepository(dao)

    val pollList: StateFlow<List<PollEntity>> =
        repository.allPolls.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val firebaseRepository = FirebaseRepository()

    private val _syncStatus = MutableStateFlow<String?>(null)
    val syncStatus: StateFlow<String?> = _syncStatus

    private val apiService = WikiApiService.create()

    private val _wikiData = MutableStateFlow<WikiSummary?>(null)
    val wikiData: StateFlow<WikiSummary?> = _wikiData

    private val _apiLoading = MutableStateFlow(false)
    val apiLoading: StateFlow<Boolean> = _apiLoading

    private val _apiError = MutableStateFlow<String?>(null)
    val apiError: StateFlow<String?> = _apiError

    private val _selectedTopicIndex = MutableStateFlow(0)
    val selectedTopicIndex: StateFlow<Int> = _selectedTopicIndex

    private val _currentLatitude = MutableStateFlow<Double?>(null)
    val currentLatitude: StateFlow<Double?> = _currentLatitude

    private val _currentLongitude = MutableStateFlow<Double?>(null)
    val currentLongitude: StateFlow<Double?> = _currentLongitude

    private val _locationName = MutableStateFlow("Unknown Location")
    val locationName: StateFlow<String> = _locationName

    private val _locationLoading = MutableStateFlow(false)
    val locationLoading: StateFlow<Boolean> = _locationLoading

    // --- AUTH (Firebase Authentication) ---
    private val auth = FirebaseAuth.getInstance()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError

    private val _authLoading = MutableStateFlow(false)
    val authLoading: StateFlow<Boolean> = _authLoading

    private val _profileUsername = MutableStateFlow(auth.currentUser?.displayName ?: "")
    val profileUsername: StateFlow<String> = _profileUsername

    private val _profileEmail = MutableStateFlow(auth.currentUser?.email ?: "")
    val profileEmail: StateFlow<String> = _profileEmail

    val username: String get() = _profileUsername.value
    val email: String get() = _profileEmail.value

    private fun refreshProfile() {
        _profileUsername.value = auth.currentUser?.displayName ?: ""
        _profileEmail.value = auth.currentUser?.email ?: ""
    }

    init {
        viewModelScope.launch {
            if (dao.getPollCount() == 0) {
                val initialPolls = listOf(
                    PollEntity(
                        question = "Should campus transport services operate 24/7 for student safety?",
                        option1 = "Strongly Support", option2 = "Support with Conditions", option3 = "Not Necessary",
                        vote1 = 18, vote2 = 9, vote3 = 4, userHasVoted = false,
                        impactInfo = "This consultation focuses on improving student mobility and safety."
                    ),
                    PollEntity(
                        question = "Should scholarship allocation reports be made publicly accessible to students?",
                        option1 = "Yes, fully transparent", option2 = "Only summary reports", option3 = "No public access needed",
                        vote1 = 32, vote2 = 11, vote3 = 3, userHasVoted = false,
                        impactInfo = "This proposal strengthens transparency and accountability."
                    ),
                    PollEntity(
                        question = "Should ethical leadership training be mandatory?",
                        option1 = "Mandatory", option2 = "Optional", option3 = "Not necessary",
                        vote1 = 27, vote2 = 8, vote3 = 5, userHasVoted = false,
                        impactInfo = "Encourages responsible leadership among students."
                    ),
                    PollEntity(
                        question = "Should mental health hotline be 24/7?",
                        option1 = "Highly Important", option2 = "Moderately Important", option3 = "Low Priority",
                        vote1 = 41, vote2 = 12, vote3 = 2, userHasVoted = false,
                        impactInfo = "Supports student wellbeing and crisis response."
                    ),
                    PollEntity(
                        question = "Should monthly student meetings be implemented?",
                        option1 = "Yes", option2 = "Sometimes", option3 = "No",
                        vote1 = 24, vote2 = 10, vote3 = 4, userHasVoted = false,
                        impactInfo = "Improves communication between students and management."
                    )
                )
                initialPolls.forEach { repository.insertPoll(it) }
            }
        }
    }

    //AUTH FUNCTIONS

    fun login(email: String, pass: String, onSuccess: () -> Unit) {
        _authError.value = null

        if (email.isBlank() || pass.isBlank()) {
            _authError.value = "Email and password cannot be empty."
            return
        }

        _authLoading.value = true

        auth.signInWithEmailAndPassword(email.trim(), pass)
            .addOnSuccessListener {
                _authLoading.value = false
                refreshProfile()
                onSuccess()
            }
            .addOnFailureListener { exception ->
                _authLoading.value = false
                _authError.value = when {
                    exception.message?.contains("no user record") == true ->
                        "No account found with this email."
                    exception.message?.contains("password is invalid") == true ->
                        "Wrong password. Please try again."
                    else -> "Login failed: ${exception.message}"
                }
            }
    }

    fun register(
        displayName: String,
        email: String,
        pass: String,
        confirmPass: String,
        onSuccess: () -> Unit
    ) {
        _authError.value = null

        if (displayName.isBlank()) {
            _authError.value = "Username cannot be empty."
            return
        }
        if (email.isBlank() || pass.isBlank()) {
            _authError.value = "Email and password cannot be empty."
            return
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
            _authError.value = "Please enter a valid email address."
            return
        }
        if (pass.length < 6) {
            _authError.value = "Password must be at least 6 characters."
            return
        }
        if (pass != confirmPass) {
            _authError.value = "Passwords do not match."
            return
        }

        _authLoading.value = true

        auth.createUserWithEmailAndPassword(email.trim(), pass)
            .addOnSuccessListener { result ->
                val profileUpdate = UserProfileChangeRequest.Builder()
                    .setDisplayName(displayName.trim())
                    .build()

                result.user?.updateProfile(profileUpdate)
                    ?.addOnSuccessListener {
                        _authLoading.value = false
                        refreshProfile()
                        onSuccess()
                    }
                    ?.addOnFailureListener {
                        _authLoading.value = false
                        refreshProfile()
                        onSuccess()
                    }
            }
            .addOnFailureListener { exception ->
                _authLoading.value = false
                _authError.value = when {
                    exception.message?.contains("email address is already in use") == true ->
                        "This email is already registered. Please login."
                    exception.message?.contains("badly formatted") == true ->
                        "Invalid email format."
                    else -> "Registration failed: ${exception.message}"
                }
            }
    }

    fun updateProfile(newName: String, newEmail: String) {
        val user = auth.currentUser ?: return
        val profileUpdate = UserProfileChangeRequest.Builder()
            .setDisplayName(newName.trim())
            .build()
        user.updateProfile(profileUpdate).addOnSuccessListener {
            refreshProfile()
        }
    }

    fun logout() {
        auth.signOut()
        _profileUsername.value = ""
        _profileEmail.value = ""
    }

    fun isLoggedIn(): Boolean = auth.currentUser != null

    fun clearAuthError() {
        _authError.value = null
    }

    // --- POLL FUNCTIONS ---

    fun addPoll(question: String, options: List<String>, impactInfo: String, deadlineMillis: Long? = null) {
        viewModelScope.launch {
            val filteredOptions = options.filter { it.isNotBlank() }
            val newPoll = PollEntity(
                question = question,
                option1 = filteredOptions.getOrElse(0) { "" },
                option2 = filteredOptions.getOrElse(1) { "" },
                option3 = filteredOptions.getOrElse(2) { "" },
                vote1 = 0, vote2 = 0, vote3 = 0,
                userHasVoted = false,
                impactInfo = impactInfo,
                deadlineMillis = deadlineMillis
            )
            repository.insertPoll(newPoll)

            _syncStatus.value = "Syncing to cloud..."
            val success = firebaseRepository.syncPollToCloud(newPoll)
            _syncStatus.value = if (success) "Synced to community cloud ✓" else "Saved locally only"
        }
    }

    fun vote(pollId: Int, optionIndex: Int) {
        viewModelScope.launch {
            val poll = pollList.value.find { it.id == pollId } ?: return@launch
            if (poll.userHasVoted) return@launch

            val deadline = poll.deadlineMillis
            if (deadline != null && System.currentTimeMillis() > deadline) return@launch

            val updatedPoll = when (optionIndex) {
                0 -> poll.copy(vote1 = poll.vote1 + 1, userHasVoted = true)
                1 -> poll.copy(vote2 = poll.vote2 + 1, userHasVoted = true)
                else -> poll.copy(vote3 = poll.vote3 + 1, userHasVoted = true)
            }
            repository.updatePoll(updatedPoll)
            firebaseRepository.syncPollToCloud(updatedPoll)
        }
    }

    fun getTotalVotes(): Int {
        return pollList.value.sumOf { it.vote1 + it.vote2 + it.vote3 }
    }

    fun fetchCivicContext(topicIndex: Int = _selectedTopicIndex.value) {
        viewModelScope.launch {
            _selectedTopicIndex.value = topicIndex
            _apiLoading.value = true
            _apiError.value = null
            _wikiData.value = null
            try {
                val topic = WikiApiService.CIVIC_TOPICS[topicIndex].first
                val result = apiService.getCivicContext(topic)
                _wikiData.value = result
            } catch (e: Exception) {
                e.printStackTrace()
                _apiError.value = "Failed to load civic data: ${e.message}"
            } finally {
                _apiLoading.value = false
            }
        }
    }

    fun fetchCountryData() = fetchCivicContext()

    fun fetchCurrentLocation() {
        viewModelScope.launch {
            _locationLoading.value = true

            val location = LocationHelper.getCurrentLocation(getApplication())

            if (location != null) {

                _currentLatitude.value = location.latitude
                _currentLongitude.value = location.longitude

                try {
                    val geocoder = Geocoder(
                        getApplication(),
                        Locale.getDefault()
                    )

                    val addresses = geocoder.getFromLocation(
                        location.latitude,
                        location.longitude,
                        1
                    )

                    if (!addresses.isNullOrEmpty()) {

                        val address = addresses[0]

                        _locationName.value =
                            address.locality
                                ?: address.subLocality
                                        ?: address.subAdminArea
                                        ?: address.adminArea
                                        ?: "Unknown Location"
                    }

                } catch (e: Exception) {
                    _locationName.value = "Location unavailable"
                }
            }

            _locationLoading.value = false
        }
    }

    fun clearSyncStatus() {
        _syncStatus.value = null
    }
}