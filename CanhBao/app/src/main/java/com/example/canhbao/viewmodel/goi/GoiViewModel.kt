package com.example.canhbao.viewmodel.goi

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.canhbao.data.auth.FirebaseTokenProvider
import com.example.canhbao.data.model.sos.goi.GoiResponseDto
import com.example.canhbao.data.model.sos.goi.MuaGoiRequestDTO
import com.example.canhbao.data.model.sos.goi.MuaGoiUserResponseDto
import com.example.canhbao.data.network.BaoCaoSuCoApi
import com.example.canhbao.data.network.SocketClientProvider
import com.example.canhbao.data.network.UserSocketManager
import com.google.android.gms.tasks.Tasks
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class GoiViewModel(private val api: BaoCaoSuCoApi) : ViewModel() {

    private val _goiList = MutableStateFlow<List<GoiResponseDto>>(emptyList())
    val goiList: StateFlow<List<GoiResponseDto>> = _goiList

    private val _myPackages = MutableStateFlow<List<MuaGoiUserResponseDto>>(emptyList())
    val myPackages: StateFlow<List<MuaGoiUserResponseDto>> = _myPackages

    // Quản lý thông qua UserSocketManager tập trung
    private var userSocketManager: UserSocketManager? = null

    private val _socketErrorMessage = MutableStateFlow<String?>(null)
    val socketErrorMessage: StateFlow<String?> = _socketErrorMessage



    // Kết nối Socket thông qua Provider tập trung
    // Kết nối Socket thông qua Provider tập trung
    fun connectSocket() {
        viewModelScope.launch {

            try {

                val activeClient = SocketClientProvider.ensureConnected()

                // Kiểm tra null an toàn trước khi dùng
                if (activeClient == null) {
                    Log.w("WebSocket_Goi", "Không thể kết nối socket (activeClient = null)")
                    return@launch
                }

                if (userSocketManager != null) {
                    return@launch
                }

                userSocketManager =
                    UserSocketManager(activeClient).apply {

                        subscribe(object : UserSocketManager.Callback {

                            override fun onPackageRefresh() {
                                Log.d(
                                    "WebSocket_Goi",
                                    "🔄 Nhận tín hiệu làm mới Gói cứu trợ"
                                )
                                fetchMyPackages()
                            }

                            override fun onHistoryRefresh() {}
                            override fun onSosRefresh() {}
                            override fun onInvoiceUpdate(json: String) {}
                            override fun onUserStats(json: String) {}
                            override fun onNewInvoice(json: String) {}
                            override fun onPaymentUpdate(json: String) {}
                        })
                    }

            } catch (e: Exception) {
                Log.e("WebSocket_Goi", "Socket lỗi ${e.message}")
            }
        }
    }

    fun fetchGoi() {
        viewModelScope.launch {
            try {
                val response = api.getDanhSachGoi()
                _goiList.value = response
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun fetchMyPackages() {
        viewModelScope.launch {
            try {
                val token = FirebaseTokenProvider.getToken()
                val response = api.getGoiCuaToi("Bearer $token")
                _myPackages.value = response
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun clearSocketError() {
        _socketErrorMessage.value = null
    }

    fun muaGoi(goiId: Long, onResult: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            try {
                val token = FirebaseTokenProvider.getToken()
                val response = api.dangKyMuaGoi(
                    "Bearer $token",
                    MuaGoiRequestDTO(goiId)
                )

                if (response.isSuccessful) {
                    fetchMyPackages()
                    onResult(true, null)
                } else {
                    onResult(false, response.errorBody()?.string())
                }
            } catch (e: Exception) {
                onResult(false, "Lỗi mạng")
            }
        }
    }

    fun huyGoi(idMuaGoi: Long, onResult: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            try {
                val token = FirebaseTokenProvider.getToken()
                val response = api.cancelMuaGoi("Bearer $token", idMuaGoi)

                if (response.isSuccessful) {
                    fetchMyPackages()
                    onResult(true, "Hủy thành công")
                } else {
                    onResult(false, response.errorBody()?.string())
                }
            } catch (e: Exception) {
                onResult(false, "Lỗi mạng")
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        userSocketManager = null
        Log.w("WebSocket_Goi", "🧹 Đã giải phóng luồng tham chiếu Socket Manager tại GoiViewModel.")
    }
}