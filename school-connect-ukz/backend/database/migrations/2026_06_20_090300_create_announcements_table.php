<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::create('announcements', function (Blueprint $table) {
            $table->id();
            $table->string('title');
            $table->text('content');
            // type : annonce générale, examen, reunion, paiement (échéance)
            $table->string('type')->default('annonce');
            // null = annonce visible par tous les parents ; sinon limitée à une classe
            $table->foreignId('classroom_id')->nullable()->constrained()->nullOnDelete();
            $table->timestamp('published_at')->useCurrent();
            $table->timestamps();
        });
    }

    public function down(): void
    {
        Schema::dropIfExists('announcements');
    }
};
