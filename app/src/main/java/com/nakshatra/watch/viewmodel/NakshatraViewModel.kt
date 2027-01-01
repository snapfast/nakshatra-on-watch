package com.nakshatra.watch.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.nakshatra.watch.astronomy.NakshatraCalculator
import com.nakshatra.watch.data.HoraLocation
import com.nakshatra.watch.data.Nakshatra
import com.nakshatra.watch.data.NakshatraInfo
import com.nakshatra.watch.service.NakshatraAlarmReceiver
import com.nakshatra.watch.service.NakshatraCheckWorker
import com.nakshatra.watch.service.NakshatraMonitorService
import com.nakshatra.watch.service.NakshatraNotificationHelper
import com.nakshatra.watch.service.NakshatraPreferences
import com.nakshatra.watch.widget.NakshatraWidgetProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * ViewModel for Moon Nakshatra, Pada, Panchang, and Planetary Hora tracking.
 */
class NakshatraViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = NakshatraPreferences.getInstance(application)

    private val _nakshatraInfo = MutableStateFlow<NakshatraInfo?>(null)
    val nakshatraInfo: StateFlow<NakshatraInfo?> = _nakshatraInfo.asStateFlow()

    private val _nakshatraInfoLiveData = MutableLiveData<NakshatraInfo?>()
    val nakshatraInfoLiveData: LiveData<NakshatraInfo?> = _nakshatraInfoLiveData

    private val _isMonitoringEnabled = MutableStateFlow(prefs.isServiceEnabled)
    val isMonitoringEnabled: StateFlow<Boolean> = _isMonitoringEnabled.asStateFlow()

    private val _isNakshatraAlertEnabled = MutableStateFlow(prefs.isNakshatraAlertEnabled)
    val isNakshatraAlertEnabled: StateFlow<Boolean> = _isNakshatraAlertEnabled.asStateFlow()

    private val _isPadaAlertEnabled = MutableStateFlow(prefs.isPadaAlertEnabled)
    val isPadaAlertEnabled: StateFlow<Boolean> = _isPadaAlertEnabled.asStateFlow()

    private val _isHoraAlertEnabled = MutableStateFlow(prefs.isHoraAlertEnabled)
    val isHoraAlertEnabled: StateFlow<Boolean> = _isHoraAlertEnabled.asStateFlow()

    private val _isForegroundServiceActive = MutableStateFlow(NakshatraMonitorService.isServiceRunning)
    val isForegroundServiceActive: StateFlow<Boolean> = _isForegroundServiceActive.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        loadData()
        startPeriodicUIRefresh()
    }

    fun refresh() {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            _isLoading.value = true
            val info = withContext(Dispatchers.Default) {
                NakshatraCalculator.calculateCurrentInfo(location = prefs.getHoraLocation())
            }
            _nakshatraInfo.value = info
            _nakshatraInfoLiveData.value = info
            _isForegroundServiceActive.value = NakshatraMonitorService.isServiceRunning
            _isLoading.value = false

            withContext(Dispatchers.IO) {
                NakshatraAlarmReceiver.scheduleNextAlarms(getApplication(), info)
                NakshatraWidgetProvider.updateAllWidgets(getApplication(), info)
            }
        }
    }

    private fun startPeriodicUIRefresh() {
        viewModelScope.launch {
            while (isActive) {
                delay(30_000L)
                val info = withContext(Dispatchers.Default) {
                    NakshatraCalculator.calculateCurrentInfo(location = prefs.getHoraLocation())
                }
                _nakshatraInfo.value = info
                _nakshatraInfoLiveData.value = info
                _isForegroundServiceActive.value = NakshatraMonitorService.isServiceRunning
            }
        }
    }

    fun setMonitoringEnabled(enabled: Boolean) {
        prefs.isServiceEnabled = enabled
        _isMonitoringEnabled.value = enabled

        val info = _nakshatraInfo.value
        if (enabled) {
            NakshatraCheckWorker.enqueuePeriodicWork(getApplication())
            if (info != null) {
                NakshatraAlarmReceiver.scheduleNextAlarms(getApplication(), info)
            }
            if (_isForegroundServiceActive.value) {
                NakshatraMonitorService.start(getApplication())
            }
        } else {
            NakshatraCheckWorker.cancelPeriodicWork(getApplication())
            if (info != null) {
                NakshatraAlarmReceiver.scheduleNextAlarms(getApplication(), info)
            }
            NakshatraMonitorService.stop(getApplication())
            _isForegroundServiceActive.value = false
        }
    }

    fun setNakshatraAlertEnabled(enabled: Boolean) {
        prefs.isNakshatraAlertEnabled = enabled
        _isNakshatraAlertEnabled.value = enabled
        _nakshatraInfo.value?.let { info ->
            NakshatraAlarmReceiver.scheduleNextAlarms(getApplication(), info)
        }
    }

    fun setPadaAlertEnabled(enabled: Boolean) {
        prefs.isPadaAlertEnabled = enabled
        _isPadaAlertEnabled.value = enabled
        _nakshatraInfo.value?.let { info ->
            NakshatraAlarmReceiver.scheduleNextAlarms(getApplication(), info)
        }
    }

    fun setHoraAlertEnabled(enabled: Boolean) {
        prefs.isHoraAlertEnabled = enabled
        _isHoraAlertEnabled.value = enabled
        _nakshatraInfo.value?.let { info ->
            NakshatraAlarmReceiver.scheduleNextAlarms(getApplication(), info)
        }
    }

    fun setHoraLocation(location: HoraLocation) {
        prefs.setHoraLocation(location)
        loadData()
    }

    fun resetHoraLocationToDefault() {
        prefs.clearCustomHoraLocation()
        loadData()
    }

    fun toggleForegroundService(enable: Boolean) {
        if (enable) {
            NakshatraMonitorService.start(getApplication())
            _isForegroundServiceActive.value = true
        } else {
            NakshatraMonitorService.stop(getApplication())
            _isForegroundServiceActive.value = false
        }
    }

    fun sendTestNakshatraNotification() {
        viewModelScope.launch(Dispatchers.Default) {
            val info = _nakshatraInfo.value ?: NakshatraCalculator.calculateCurrentInfo(location = prefs.getHoraLocation())
            val prevNakshatra = Nakshatra.getByIndex((info.currentNakshatra.index + 26) % 27)
            withContext(Dispatchers.Main) {
                NakshatraNotificationHelper.sendTransitionNotification(
                    context = getApplication(),
                    oldNakshatra = prevNakshatra,
                    newNakshatra = info.currentNakshatra,
                    newPada = info.currentPada,
                    isTest = true
                )
            }
        }
    }

    fun sendTestPadaNotification() {
        viewModelScope.launch(Dispatchers.Default) {
            val info = _nakshatraInfo.value ?: NakshatraCalculator.calculateCurrentInfo(location = prefs.getHoraLocation())
            val prevPada = if (info.currentPada > 1) info.currentPada - 1 else 4
            withContext(Dispatchers.Main) {
                NakshatraNotificationHelper.sendPadaChangeNotification(
                    context = getApplication(),
                    oldPada = prevPada,
                    info = info,
                    isTest = true
                )
            }
        }
    }

    fun sendTestHoraNotification() {
        viewModelScope.launch(Dispatchers.Default) {
            val info = _nakshatraInfo.value ?: NakshatraCalculator.calculateCurrentInfo(location = prefs.getHoraLocation())
            withContext(Dispatchers.Main) {
                NakshatraNotificationHelper.sendHoraChangeNotification(
                    context = getApplication(),
                    info = info,
                    isTest = true
                )
            }
        }
    }
}
