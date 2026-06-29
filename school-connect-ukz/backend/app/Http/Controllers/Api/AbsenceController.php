<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Api\Concerns\AuthorizesStudentAccess;
use App\Http\Controllers\Controller;
use App\Http\Resources\AbsenceResource;
use App\Models\Student;
use Illuminate\Http\Request;

class AbsenceController extends Controller
{
    use AuthorizesStudentAccess;

    public function index(Request $request, Student $student)
    {
        $this->authorizeStudentAccess($request, $student);

        $absences = $student->absences()->orderByDesc('date')->get();

        return response()->json([
            'count' => $absences->count(),
            'absences' => AbsenceResource::collection($absences),
        ]);
    }
}
