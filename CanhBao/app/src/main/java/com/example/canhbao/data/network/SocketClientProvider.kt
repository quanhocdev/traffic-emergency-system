package com.example.canhbao.data.network

import android.util.Log
import com.example.canhbao.data.auth.FirebaseTokenProvider
import io.reactivex.android.schedulers.AndroidSchedulers
import okhttp3.OkHttpClient
import kotlinx.coroutines.suspendCancellableCoroutine
import ua.naiksoftware.stomp.Stomp
import ua.naiksoftware.stomp.StompClient
import ua.naiksoftware.stomp.dto.LifecycleEvent
import ua.naiksoftware.stomp.dto.StompHeader
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume


object SocketClientProvider {

    private var _stompClient: StompClient? = null
    private var currentToken: String? = null

    val stompClient: StompClient
        get() = _stompClient
            ?: throw IllegalStateException("Socket chưa init")

    fun initNewClient(token: String) {

        if (_stompClient != null && currentToken == token) {
            Log.d("SOCKET_DEBUG", "Reuse socket")
            return
        }

        try {
            _stompClient?.disconnect()
        } catch (e: Exception) {}

        val okHttpClient = OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(0, TimeUnit.SECONDS)
            .writeTimeout(10, TimeUnit.SECONDS)
            .build()

        val client = Stomp.over(
            Stomp.ConnectionProvider.OKHTTP,
            AppConfig.WS_PURE_URL,
            null,
            okHttpClient
        )

        client.withClientHeartbeat(15000)
        client.withServerHeartbeat(15000)

        client.connect(
            listOf(
                StompHeader("Authorization", "Bearer $token")
            )
        )

        _stompClient = client
        currentToken = token

        Log.d("SOCKET_DEBUG", "Create socket")
    }

    suspend fun ensureConnected(): StompClient? {
        val token = FirebaseTokenProvider.getToken()
        initNewClient(token)

        return suspendCancellableCoroutine { cont ->

            val disposable = stompClient.lifecycle()
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({ event ->

                    when (event.type) {

                        LifecycleEvent.Type.OPENED -> {
                            if (cont.isActive) {
                                cont.resume(stompClient)
                            }
                        }

                        LifecycleEvent.Type.ERROR -> {
                            Log.e("SOCKET_DEBUG", "Socket connection error: ${event.exception?.message}")
                            // AN TOÀN: Kiểm tra nếu coroutine còn chờ thì trả về null hoặc xử lý nhẹ nhàng thay vì throw exception chết app
                            if (cont.isActive) {
                                // Trả về null thay vì ném exception làm crash app
                                cont.resume(null)
                            }
                        }

                        LifecycleEvent.Type.CLOSED -> {
                            Log.w("SOCKET_DEBUG", "Socket closed")
                        }

                        else -> {}
                    }

                }, { throwable ->
                    Log.e("SOCKET_DEBUG", "Lifecycle error", throwable)
                    if (cont.isActive) {
                        cont.resume(null)
                    }
                })

            cont.invokeOnCancellation {
                disposable.dispose()
            }
        }
    }
}