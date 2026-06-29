package com.ukz.schoolconnect.util

/**
 * Enveloppe générique pour le résultat d'un appel réseau : soit une donnée
 * exploitable (Success), soit un message d'erreur déjà traduit en français
 * et prêt à afficher (Error). Évite de répéter la gestion try/catch et le
 * parsing des erreurs Laravel dans chaque écran.
 */
sealed class ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>()
    data class Error(val message: String) : ApiResult<Nothing>()
}
