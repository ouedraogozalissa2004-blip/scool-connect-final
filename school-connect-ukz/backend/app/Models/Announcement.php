<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;

class Announcement extends Model
{
    protected $fillable = ['title', 'content', 'type', 'classroom_id', 'published_at'];

    protected function casts(): array
    {
        return [
            'published_at' => 'datetime',
        ];
    }

    public function classroom(): BelongsTo
    {
        return $this->belongsTo(Classroom::class);
    }

    /**
     * Annonces visibles par un élève donné : celles diffusées à toute l'école
     * (classroom_id null) ainsi que celles ciblant spécifiquement sa classe.
     */
    public static function visibleForStudent(Student $student)
    {
        return static::where(function ($query) use ($student) {
            $query->whereNull('classroom_id')
                ->orWhere('classroom_id', $student->classroom_id);
        })->orderByDesc('published_at');
    }
}
