package com.example.canhbao.viewmodel.tienich

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.canhbao.data.auth.FirebaseTokenProvider
import com.example.canhbao.data.model.suco.baocao.SuCoUserDto
import com.example.canhbao.data.model.tien.doitien.DoiTienRequestDTO
import com.example.canhbao.data.model.tien.doitien.DoiTienResponseDTO
import com.example.canhbao.data.network.BaoCaoSuCoRetrofit
import com.example.canhbao.data.network.SocketClientProvider
import com.example.canhbao.data.network.UserSocketManager
import com.google.gson.Gson
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class DoiTienViewModel : ViewModel() {

    var userDetail by mutableStateOf<SuCoUserDto?>(null)
        private set

    var lichSu by mutableStateOf<List<DoiTienResponseDTO>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var message by mutableStateOf("")
        private set

    private var userSocketManager: UserSocketManager? = null

    private val gson = Gson()

    fun init() {
        fetchUserInfo()
        fetchLichSu()
        connectSocket()
    }

    private fun fetchUserInfo() {
        viewModelScope.launch {
            try {
                val token = FirebaseTokenProvider.getToken()
                userDetail =
                    BaoCaoSuCoRetrofit.api.getUserInfo("Bearer $token")
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun fetchLichSu() {
        viewModelScope.launch {
            try {
                val token = FirebaseTokenProvider.getToken()

                lichSu =
                    BaoCaoSuCoRetrofit.api.getHistory(
                        "Bearer $token"
                    )

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun thucHienDoiTien(soDiem: Int) {

        viewModelScope.launch {

            isLoading = true

            try {

                val token = FirebaseTokenProvider.getToken()

                val response =
                    BaoCaoSuCoRetrofit.api.thucHienDoiTien(
                        "Bearer $token",
                        DoiTienRequestDTO(
                            soDiemDoi = soDiem
                        )
                    )

                if (response.isSuccessful) {

                    message =
                        response.body()?.message
                            ?: "Đổi tiền thành công"

                    fetchUserInfo()
                    fetchLichSu()

                } else {

                    message =
                        response.body()?.message
                            ?: "Đổi tiền thất bại"
                }

            } catch (e: Exception) {

                message =
                    e.message ?: "Có lỗi xảy ra"

            } finally {

                isLoading = false
                resetMessage()

            }
        }
    }

    private fun connectSocket() {

        viewModelScope.launch {

            // Kiểm tra trước để tránh gọi thừa khi đã có manager
            if (userSocketManager != null)
                return@launch

            val client =
                SocketClientProvider.ensureConnected()

            // Kiểm tra null an toàn tuyệt đối trước khi truyền vào UserSocketManager
            if (client == null) {
                Log.w("DoiTienVM", "Không thể kết nối socket (client = null)")
                return@launch
            }

            userSocketManager =
                UserSocketManager(client).apply {

                    subscribe(object : UserSocketManager.Callback {

                        override fun onUserStats(json: String) {

                            try {

                                userDetail =
                                    gson.fromJson(
                                        json,
                                        SuCoUserDto::class.java
                                    )

                                Log.d(
                                    "DoiTienVM",
                                    "User updated realtime"
                                )

                            } catch (e: Exception) {
                                e.printStackTrace()
                            }

                        }

                        override fun onHistoryRefresh() {
                            fetchLichSu()
                        }

                        override fun onPackageRefresh() {}

                        override fun onSosRefresh() {}

                        override fun onInvoiceUpdate(json: String) {}

                        override fun onNewInvoice(json: String) {}

                        override fun onPaymentUpdate(json: String) {}

                    })

                }

        }

    }

    private fun resetMessage() {

        viewModelScope.launch {

            delay(3000)

            message = ""

        }

    }

    override fun onCleared() {

        super.onCleared()

        userSocketManager = null

    }

}