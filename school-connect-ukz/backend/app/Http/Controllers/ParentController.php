<?php

namespace App\Http\Controllers;

use App\Models\Student;
use App\Models\User;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Hash;
use Illuminate\Validation\Rule;

class ParentController extends Controller
{
    /**
     * Liste des comptes parents, avec leurs enfants déjà rattachés.
     */
    public function index()
    {
        $parents = User::where('role', 'parent')
            ->withCount('students')
            ->with('students')
            ->orderBy('name')
            ->get();

        return view('parents.index', compact('parents'));
    }

    /**
     * Formulaire de création d'un compte parent.
     */
    public function create()
    {
        $students = Student::with('classroom')->orderBy('first_name')->get();

        return view('parents.create', [
            'students' => $students,
            'linkedStudentIds' => [],
        ]);
    }

    /**
     * Enregistre le nouveau compte parent et rattache les enfants choisis.
     */
    public function store(Request $request)
    {
        $validated = $request->validate([
            'name' => 'required|string|max:255',
            'email' => 'required|email|unique:users,email',
            'password' => 'required|string|min:6|confirmed',
            'children' => 'array',
            'children.*' => 'exists:students,id',
        ]);

        $parent = User::create([
            'name' => $validated['name'],
            'email' => $validated['email'],
            'password' => Hash::make($validated['password']),
            'role' => 'parent',
        ]);

        Student::whereIn('id', $validated['children'] ?? [])->update(['parent_id' => $parent->id]);

        return redirect()->route('parents.index')->with('success', 'Compte parent créé avec succès !');
    }

    /**
     * Formulaire de modification d'un compte parent (profil + enfants rattachés).
     */
    public function edit(User $parent)
    {
        abort_if($parent->role !== 'parent', 404);

        $students = Student::with('classroom')->orderBy('first_name')->get();
        $linkedStudentIds = $parent->students()->pluck('id')->toArray();

        return view('parents.edit', compact('parent', 'students', 'linkedStudentIds'));
    }

    /**
     * Met à jour le profil du parent et la liste des enfants rattachés.
     * Le mot de passe n'est changé que s'il est renseigné.
     */
    public function update(Request $request, User $parent)
    {
        abort_if($parent->role !== 'parent', 404);

        $validated = $request->validate([
            'name' => 'required|string|max:255',
            'email' => ['required', 'email', Rule::unique('users', 'email')->ignore($parent->id)],
            'password' => 'nullable|string|min:6|confirmed',
            'children' => 'array',
            'children.*' => 'exists:students,id',
        ]);

        $parent->name = $validated['name'];
        $parent->email = $validated['email'];
        if (!empty($validated['password'])) {
            $parent->password = Hash::make($validated['password']);
        }
        $parent->save();

        // On détache d'abord tous les enfants actuellement rattachés à ce
        // parent, puis on rattache uniquement ceux sélectionnés dans le
        // formulaire : cela gère proprement les ajouts ET les retraits.
        Student::where('parent_id', $parent->id)->update(['parent_id' => null]);
        Student::whereIn('id', $validated['children'] ?? [])->update(['parent_id' => $parent->id]);

        return redirect()->route('parents.index')->with('success', 'Compte parent mis à jour !');
    }

    /**
     * Supprime un compte parent. Les élèves rattachés ne sont pas supprimés :
     * leur parent_id repasse simplement à null (cf. migration parent_id).
     */
    public function destroy(User $parent)
    {
        abort_if($parent->role !== 'parent', 404);

        $parent->delete();

        return redirect()->route('parents.index')->with('success', 'Compte parent supprimé.');
    }
}
