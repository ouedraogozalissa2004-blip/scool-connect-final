<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Api\Concerns\AuthorizesStudentAccess;
use App\Http\Controllers\Controller;
use App\Http\Resources\GradeResource;
use App\Models\Student;
use Illuminate\Http\Request;

class GradeController extends Controller
{
    use AuthorizesStudentAccess;

    /**
     * Liste des matières enseignées dans la classe de l'élève.
     */
    public function subjects(Request $request, Student $student)
    {
        $this->authorizeStudentAccess($request, $student);

        $subjects = $student->classroom->subjects()->orderBy('name')->get(['id', 'name']);

        return response()->json($subjects);
    }

    /**
     * Notes de l'élève, regroupées par trimestre, avec la moyenne calculée
     * pour chaque trimestre ainsi que la moyenne générale.
     *
     * Filtre optionnel : ?quarter=1|2|3 pour ne récupérer qu'un trimestre.
     */
    public function index(Request $request, Student $student)
    {
        $this->authorizeStudentAccess($request, $student);

        $requestedQuarter = $request->query('quarter');
        $quarters = $requestedQuarter ? [(int) $requestedQuarter] : [1, 2, 3];

        $result = [];
        foreach ($quarters as $quarter) {
            $grades = $student->grades()
                ->where('quarter', $quarter)
                ->with('subject')
                ->orderBy('subject_id')
                ->get();

            $result[$quarter] = [
                'quarter' => $quarter,
                'average' => $student->quarterAverage($quarter),
                'grades' => GradeResource::collection($grades),
            ];
        }

        return response()->json([
            'general_average' => $student->averageScore(),
            'quarters' => $result,
        ]);
    }
}
