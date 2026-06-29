<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Reçu de Paiement</title>
    <style>
        body { font-family: Arial, sans-serif; color: #333; }
        .receipt-box { border: 2px solid #333; padding: 25px; border-radius: 8px; }
        .header { text-align: center; border-bottom: 2px dashed #ccc; padding-bottom: 15px; margin-bottom: 15px; }
        .header h1 { margin: 0; font-size: 22px; color: #04AA6D; }
        .details { margin-bottom: 25px; line-height: 1.8; }
        .amount-box { background-color: #f4f4f4; border: 1px solid #ccc; padding: 12px; text-align: center; font-size: 18px; font-weight: bold; margin-bottom: 20px; }
        .footer { text-align: right; margin-top: 35px; font-style: italic; }
    </style>
</head>
<body>
    <div class="receipt-box">
        <div class="header">
            <h1>ÉCOLE LA GRÂCE</h1>
            <p>B.P. 1234 - Tél: +226 XX XX XX XX</p>
            <h2>REÇU DE PAIEMENT N° {{ $payment->reference ?: $payment->id }}</h2>
            <p>Date : {{ $payment->payment_date?->format('d/m/Y') ?? $payment->created_at->format('d/m/Y') }}</p>
        </div>

        <div class="details">
            <p><strong>Nom &amp; Prénom de l'Élève :</strong> {{ $payment->student->first_name }} {{ $payment->student->last_name }}</p>
            <p><strong>Classe :</strong> {{ $payment->student->classroom->name ?? 'Non définie' }}</p>
            <p><strong>Motif :</strong> Frais de scolarité</p>
        </div>

        <div class="amount-box">
            Montant Versé : {{ number_format($payment->amount_paid, 0, ',', ' ') }} FCFA
        </div>

        <div class="footer">
            <p>Le Comptable,</p>
            <p style="margin-top: 40px;">Signature et Cachet</p>
        </div>
    </div>
</body>
</html>
