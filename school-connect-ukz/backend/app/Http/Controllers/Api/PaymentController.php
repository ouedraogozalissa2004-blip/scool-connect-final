<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Api\Concerns\AuthorizesStudentAccess;
use App\Http\Controllers\Controller;
use App\Http\Resources\PaymentResource;
use App\Models\Payment;
use App\Models\Student;
use Barryvdh\DomPDF\Facade\Pdf;
use Illuminate\Auth\Access\AuthorizationException;
use Illuminate\Http\Request;

class PaymentController extends Controller
{
    use AuthorizesStudentAccess;

    /**
     * Historique des versements d'un élève + montants totaux.
     */
    public function index(Request $request, Student $student)
    {
        $this->authorizeStudentAccess($request, $student);

        $payments = $student->payments()->orderByDesc('payment_date')->get();

        return response()->json([
            'tuition_fee' => (float) ($student->classroom->tuition_fee ?? 0),
            'total_paid' => (float) $student->totalPaid(),
            'remaining_balance' => (float) $student->remainingBalance(),
            'payments' => PaymentResource::collection($payments),
        ]);
    }

    /**
     * Génère et télécharge le reçu PDF d'un versement précis.
     */
    public function receipt(Request $request, Payment $payment)
    {
        $payment->load('student.classroom');

        if (!$payment->student || $payment->student->parent_id !== $request->user()->id) {
            throw new AuthorizationException('Ce reçu ne correspond pas à un de vos enfants.');
        }

        $pdf = Pdf::loadView('payments.receipt_pdf', ['payment' => $payment]);

        $filename = 'recu-' . ($payment->reference ?: $payment->id) . '.pdf';

        return $pdf->download($filename);
    }
}
