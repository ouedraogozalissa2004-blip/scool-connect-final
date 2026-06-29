package com.ukz.schoolconnect.data.remote

object Constants {
    /**
     * Adresse de base de l'API Laravel.
     *
     * - "http://10.0.2.2:8000/api/" fonctionne pour l'émulateur Android quand
     *   vous lancez le backend avec : php artisan serve
     * - Pour un téléphone physique sur le même réseau Wi-Fi que votre PC,
     *   remplacez par l'IP locale de votre machine, ex : "http://192.168.1.50:8000/api/"
     */
    const val BASE_URL = "http://10.0.2.2:8000/api/"
}
