<?php

namespace App\Http\Controllers;

use App\Models\Absence;
use App\Models\Student;
use Illuminate\Http\Request;

class AbsenceController extends Controller
{
    public function index() {
        $absences = Absence::with('student.classroom')->orderByDesc('date')->get();
        return view('absences.index', compact('absences'));
    }

    public function create() {
        $students = Student::with('classroom')->orderBy('first_name')->get();
        return view('absences.create', compact('students'));
    }

    public function store(Request $request) {
        $validated = $request->validate([
            'student_id' => 'required|exists:students,id',
            'date'       => 'required|date',
            'reason'     => 'nullable|string|max:255',
            'justified'  => 'boolean',
        ]);

        // La case à cocher n'envoie rien quand elle n'est pas cochée
        $validated['justified'] = $request->boolean('justified');

        Absence::create($validated);
        return redirect()->route('absences.index')->with('success', 'Absence enregistrée !');
    }

    public function edit(Absence $absence) {
        $students = Student::with('classroom')->orderBy('first_name')->get();
        return view('absences.edit', compact('absence', 'students'));
    }

    public function update(Request $request, Absence $absence) {
        $validated = $request->validate([
            'student_id' => 'required|exists:students,id',
            'date'       => 'required|date',
            'reason'     => 'nullable|string|max:255',
            'justified'  => 'boolean',
        ]);

        $validated['justified'] = $request->boolean('justified');

        $absence->update($validated);
        return redirect()->route('absences.index')->with('success', 'Absence mise à jour !');
    }

    public function destroy(Absence $absence) {
        $absence->delete();
        return redirect()->route('absences.index')->with('success', 'Absence supprimée !');
    }
}
