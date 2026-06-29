<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Api\Concerns\AuthorizesStudentAccess;
use App\Http\Controllers\Controller;
use App\Http\Resources\StudentDashboardResource;
use App\Http\Resources\StudentResource;
use App\Models\Student;
use Illuminate\Http\Request;

class StudentController extends Controller
{
    use AuthorizesStudentAccess;

    /**
     * Liste des enfants du parent connecté (utile pour le sélecteur d'élève).
     */
    public function index(Request $request)
    {
        $students = $request->user()->students()->with('classroom')->get();

        return StudentResource::collection($students);
    }

    /**
     * Tableau de bord d'un élève : identité, moyenne générale, rang, dernières notes.
     */
    public function show(Request $request, Student $student)
    {
        $this->authorizeStudentAccess($request, $student);

        $student->load('classroom');

        return new StudentDashboardResource($student);
    }
}
