<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Factories\HasFactory; // <-- AJOUTÉ : Import indispensable
use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;
use Illuminate\Database\Eloquent\Relations\HasMany;

class Student extends Model
{
    use HasFactory; // <-- AJOUTÉ : Activation des factories

    protected $fillable = ['classroom_id', 'parent_id', 'first_name', 'last_name', 'photo_path'];

    public function classroom(): BelongsTo
    {
        return $this->belongsTo(\App\Models\Classroom::class);
    }

    // Le compte parent (User, role = parent) qui suit cet élève
    public function parentUser(): BelongsTo
    {
        return $this->belongsTo(User::class, 'parent_id');
    }

    public function payments(): HasMany
    {
        return $this->hasMany(\App\Models\Payment::class);
    }

    public function grades(): HasMany
    {
        return $this->hasMany(\App\Models\Grade::class);
    }

    public function absences(): HasMany
    {
        return $this->hasMany(\App\Models\Absence::class);
    }

    public function averageScore()
    {
        // 1. Calculer la moyenne brute des notes de l'élève
        $average = $this->grades()->avg('score');
        
        if (!$average) {
            return 'N/A';
        }

        // 2. Récupérer le nom de la classe (ex: CP1, CM2)
        $className = $this->classroom->name ?? '';

        // 3. Adapter le calcul pour que la moyenne finale soit toujours sur 10
        if (in_array($className, ['CP1', 'CP2', 'CE1', 'CE2'])) {
            // Déjà noté sur 10, on garde la valeur brute
            return round($average, 2) . ' / 10';
        } else {
            // Noté sur 20 (CM1, CM2), on divise par 2 pour ramener la moyenne générale sur 10
            $moyenneSurDix = $average / 2;
            return round($moyenneSurDix, 2) . ' / 10';
        }
    }

    public function totalPaid()
    {
        return $this->payments()->sum('amount_paid'); // <-- Note : utilise la colonne amount_paid
    }

    public function tuitionStatus()
    {
        $totalCost = $this->classroom->tuition_fee ?? 0;
        $paid = $this->totalPaid();
        
        if ($paid >= $totalCost) {
            return '<span style="color: green; font-weight: bold;">Scolarité Soldée</span>';
        }
        
        $remaining = $totalCost - $paid;
        return '<span style="color: red; font-weight: bold;">Reste : ' . number_format($remaining, 0, ',', ' ') . ' FCFA</span>';
    }

    /**
     * Montant restant à payer (valeur brute, utilisée par l'API mobile).
     */
    public function remainingBalance(): float
    {
        $totalCost = $this->classroom->tuition_fee ?? 0;
        return max(0, $totalCost - $this->totalPaid());
    }

    /**
     * Rang de l'élève dans sa classe, calculé à partir de la moyenne générale
     * (moyenne brute de toutes les notes, tous trimestres confondus) de chaque
     * élève de la même classe. Retourne null si aucune note n'existe.
     */
    public function rankInClass(): ?int
    {
        $classmates = static::where('classroom_id', $this->classroom_id)
            ->withAvg('grades', 'score')
            ->orderByDesc('grades_avg_score')
            ->get();

        $position = $classmates->search(function ($student) {
            return $student->id === $this->id;
        });

        if ($position === false || $this->grades()->count() === 0) {
            return null;
        }

        return $position + 1;
    }

    /**
     * Les "n" dernières notes obtenues (toutes matières, tous trimestres),
     * triées de la plus récente à la plus ancienne.
     */
    public function lastGrades(int $limit = 5)
    {
        return $this->grades()->with('subject')->latest()->take($limit)->get();
    }

    /**
     * Moyenne de l'élève pour un trimestre donné (1, 2 ou 3), sur 10.
     */
    public function quarterAverage(int $quarter)
    {
        $average = $this->grades()->where('quarter', $quarter)->avg('score');

        if (!$average) {
            return null;
        }

        $className = $this->classroom->name ?? '';

        if (in_array($className, ['CP1', 'CP2', 'CE1', 'CE2'])) {
            return round($average, 2);
        }

        return round($average / 2, 2);
    }
}
