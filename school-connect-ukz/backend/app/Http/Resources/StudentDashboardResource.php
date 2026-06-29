<?php

namespace App\Http\Resources;

use Illuminate\Http\Request;
use Illuminate\Http\Resources\Json\JsonResource;
use Illuminate\Support\Facades\Storage;

class StudentDashboardResource extends JsonResource
{
    public function toArray(Request $request): array
    {
        return [
            'id' => $this->id,
            'first_name' => $this->first_name,
            'last_name' => $this->last_name,
            'classroom' => $this->classroom?->name,
            'photo_url' => $this->photo_path ? Storage::url($this->photo_path) : null,
            'general_average' => $this->averageScore(), // ex: "7.25 / 10"
            'rank' => $this->rankInClass(),              // ex: 3 (ou null si pas de notes)
            'classmates_count' => $this->classroom?->students()->count(),
            'remaining_balance' => $this->remainingBalance(),
            'last_grades' => GradeResource::collection($this->lastGrades(5)),
        ];
    }
}
