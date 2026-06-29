<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    /**
     * On remplace l'enum('gestionnaire','enseignant') par une simple chaîne
     * afin de pouvoir ajouter le rôle "parent" utilisé par l'application mobile,
     * sans dépendre du support des ALTER ENUM (variable selon les SGBD).
     */
    public function up(): void
    {
        Schema::table('users', function (Blueprint $table) {
            $table->string('role')->default('enseignant')->change();
        });
    }

    public function down(): void
    {
        Schema::table('users', function (Blueprint $table) {
            $table->enum('role', ['gestionnaire', 'enseignant'])->default('enseignant')->change();
        });
    }
};
