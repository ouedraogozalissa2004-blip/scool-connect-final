<?php

namespace App\Http\Resources;

use Illuminate\Http\Request;
use Illuminate\Http\Resources\Json\JsonResource;

class PaymentResource extends JsonResource
{
    public function toArray(Request $request): array
    {
        return [
            'id' => $this->id,
            'reference' => $this->reference,
            'amount_paid' => (float) $this->amount_paid,
            'payment_date' => $this->payment_date?->format('Y-m-d'),
            'receipt_url' => route('api.payments.receipt', $this->id),
        ];
    }
}
