package com.ukz.schoolconnect.data.local

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.ukz.schoolconnect.data.model.Student

/**
 * Petit gestionnaire de session basé sur SharedPreferences :
 * conserve le token Sanctum, le profil et la liste des enfants du parent
 * connecté, ainsi que l'élève actuellement sélectionné dans l'application.
 */
class SessionManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("school_connect_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    var token: String?
        get() = prefs.getString(KEY_TOKEN, null)
        set(value) = prefs.edit().putString(KEY_TOKEN, value).apply()

    var parentName: String?
        get() = prefs.getString(KEY_PARENT_NAME, null)
        set(value) = prefs.edit().putString(KEY_PARENT_NAME, value).apply()

    var parentEmail: String?
        get() = prefs.getString(KEY_PARENT_EMAIL, null)
        set(value) = prefs.edit().putString(KEY_PARENT_EMAIL, value).apply()

    var selectedStudentId: Int
        get() = prefs.getInt(KEY_SELECTED_STUDENT, -1)
        set(value) = prefs.edit().putInt(KEY_SELECTED_STUDENT, value).apply()

    var children: List<Student>
        get() {
            val json = prefs.getString(KEY_CHILDREN, null) ?: return emptyList()
            val type = object : TypeToken<List<Student>>() {}.type
            return gson.fromJson(json, type) ?: emptyList()
        }
        set(value) = prefs.edit().putString(KEY_CHILDREN, gson.toJson(value)).apply()

    fun isLoggedIn(): Boolean = !token.isNullOrEmpty()

    fun selectedStudent(): Student? = children.find { it.id == selectedStudentId }

    fun clear() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val KEY_TOKEN = "token"
        private const val KEY_PARENT_NAME = "parent_name"
        private const val KEY_PARENT_EMAIL = "parent_email"
        private const val KEY_SELECTED_STUDENT = "selected_student_id"
        private const val KEY_CHILDREN = "children"
    }
}
