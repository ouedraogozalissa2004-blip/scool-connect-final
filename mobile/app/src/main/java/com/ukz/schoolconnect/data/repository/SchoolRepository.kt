package com.ukz.schoolconnect.data.repository

import com.google.gson.Gson
import com.ukz.schoolconnect.data.local.SessionManager
import com.ukz.schoolconnect.data.model.*
import com.ukz.schoolconnect.data.remote.ApiService
import com.ukz.schoolconnect.util.ApiResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.ResponseBody
import retrofit2.Response

/**
 * Point d'entrée unique pour toutes les données de l'application : chaque
 * écran (ViewModel) passe par ce repository plutôt que d'appeler directement
 * Retrofit. Cela centralise la gestion des erreurs réseau / serveur et la
 * mise à jour de la session locale (token, profil, enfants).
 */
class SchoolRepository(
    private val api: ApiService,
    private val sessionManager: SessionManager
) {

    suspend fun login(email: String, password: String): ApiResult<LoginResponse> =
        safeCall { api.login(LoginRequest(email, password)) }.also { result ->
            if (result is ApiResult.Success) {
                sessionManager.token = result.data.token
                sessionManager.parentName = result.data.user.name
                sessionManager.parentEmail = result.data.user.email
                sessionManager.children = result.data.children
                // Si le parent n'a qu'un seul enfant, on le présélectionne directement
                if (result.data.children.size == 1) {
                    sessionManager.selectedStudentId = result.data.children.first().id
                }
            }
        }

    suspend fun logout(): ApiResult<MessageResponse> {
        val result = safeCall { api.logout() }
        // Que la requête réussisse ou non (le token a pu déjà expirer côté
        // serveur), on efface systématiquement la session locale.
        sessionManager.clear()
        return result
    }

    suspend fun me(): ApiResult<MeResponse> = safeCall { api.me() }

    suspend fun changePassword(current: String, new: String, confirmation: String): ApiResult<MessageResponse> =
        safeCall { api.changePassword(ChangePasswordRequest(current, new, confirmation)) }

    suspend fun getChildren(): ApiResult<List<Student>> = safeCall { api.getChildren() }

    suspend fun getStudentDashboard(studentId: Int): ApiResult<StudentDashboard> =
        safeCall { api.getStudentDashboard(studentId) }

    suspend fun getSubjects(studentId: Int): ApiResult<List<Subject>> =
        safeCall { api.getSubjects(studentId) }

    suspend fun getGrades(studentId: Int, quarter: Int? = null): ApiResult<GradesResponse> =
        safeCall { api.getGrades(studentId, quarter) }

    suspend fun getPayments(studentId: Int): ApiResult<PaymentsResponse> =
        safeCall { api.getPayments(studentId) }

    suspend fun getAbsences(studentId: Int): ApiResult<AbsencesResponse> =
        safeCall { api.getAbsences(studentId) }

    suspend fun getAnnouncements(studentId: Int): ApiResult<List<Announcement>> =
        safeCall { api.getAnnouncements(studentId) }

    suspend fun downloadReceipt(paymentId: Int): ApiResult<ResponseBody> =
        safeCall { api.downloadReceipt(paymentId) }

    /**
     * Exécute un appel Retrofit sur un thread d'IO, et transforme le résultat
     * en [ApiResult] : succès avec le corps de la réponse, ou erreur avec un
     * message exploitable directement par l'interface (extrait du JSON
     * d'erreur renvoyé par Laravel quand c'est possible).
     */
    private suspend fun <T> safeCall(block: suspend () -> Response<T>): ApiResult<T> =
        withContext(Dispatchers.IO) {
            try {
                val response = block()
                val body = response.body()
                if (response.isSuccessful && body != null) {
                    ApiResult.Success(body)
                } else {
                    ApiResult.Error(parseErrorMessage(response))
                }
            } catch (e: java.io.IOException) {
                ApiResult.Error("Impossible de joindre le serveur. Vérifiez votre connexion.")
            } catch (e: Exception) {
                ApiResult.Error("Une erreur est survenue. Veuillez réessayer.")
            }
        }

    private fun <T> parseErrorMessage(response: Response<T>): String {
        return try {
            val errorBody = response.errorBody()?.string()
            val parsed = Gson().fromJson(errorBody, ApiErrorResponse::class.java)
            // Laravel renvoie soit {"message": "..."} soit
            // {"message": "...", "errors": {"champ": ["erreur 1", ...]}}
            parsed?.errors?.values?.firstOrNull()?.firstOrNull()
                ?: parsed?.message
                ?: "Une erreur est survenue (code ${response.code()})."
        } catch (e: Exception) {
            "Une erreur est survenue (code ${response.code()})."
        }
    }
}
