<?php

namespace App\Http\Resources;

use Illuminate\Http\Request;
use Illuminate\Http\Resources\Json\JsonResource;

class AnnouncementResource extends JsonResource
{
    public function toArray(Request $request): array
    {
        return [
            'id' => $this->id,
            'title' => $this->title,
            'content' => $this->content,
            'type' => $this->type, // annonce | examen | reunion | paiement
            'classroom' => $this->classroom?->name, // null = annonce générale
            'published_at' => $this->published_at?->format('Y-m-d H:i'),
        ];
    }
}
