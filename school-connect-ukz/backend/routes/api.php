<?php

use App\Http\Controllers\Api\AbsenceController;
use App\Http\Controllers\Api\AnnouncementController;
use App\Http\Controllers\Api\AuthController;
use App\Http\Controllers\Api\GradeController;
use App\Http\Controllers\Api\PaymentController;
use App\Http\Controllers\Api\StudentController;
use Illuminate\Support\Facades\Route;

/*
|--------------------------------------------------------------------------
| API Routes - Espace Parent (application mobile)
|--------------------------------------------------------------------------
|
| Toutes ces routes sont sans état (stateless) et sécurisées par un token
| Sanctum envoyé dans l'en-tête "Authorization: Bearer {token}".
|
*/

// Routes publiques (pas encore connecté)
Route::post('/login', [AuthController::class, 'login'])->name('api.login');

// Routes protégées : il faut un token valide ET un compte de rôle "parent"
Route::middleware(['auth:sanctum', 'parent'])->group(function () {

    Route::post('/logout', [AuthController::class, 'logout'])->name('api.logout');
    Route::get('/me', [AuthController::class, 'me'])->name('api.me');
    Route::put('/password', [AuthController::class, 'changePassword'])->name('api.password.update');

    // Liste des enfants du parent connecté
    Route::get('/students', [StudentController::class, 'index'])->name('api.students.index');

    // Tableau de bord, notes, paiements, absences et annonces d'un élève donné
    Route::prefix('/students/{student}')->group(function () {
        Route::get('/', [StudentController::class, 'show'])->name('api.students.show');
        Route::get('/subjects', [GradeController::class, 'subjects'])->name('api.students.subjects');
        Route::get('/grades', [GradeController::class, 'index'])->name('api.students.grades');
        Route::get('/payments', [PaymentController::class, 'index'])->name('api.students.payments');
        Route::get('/absences', [AbsenceController::class, 'index'])->name('api.students.absences');
        Route::get('/announcements', [AnnouncementController::class, 'index'])->name('api.students.announcements');
    });

    // Téléchargement du reçu PDF d'un versement précis
    Route::get('/payments/{payment}/receipt', [PaymentController::class, 'receipt'])->name('api.payments.receipt');
});
