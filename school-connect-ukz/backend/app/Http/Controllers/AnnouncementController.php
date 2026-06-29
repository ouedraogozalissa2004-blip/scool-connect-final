<?php

namespace App\Http\Controllers;

use App\Models\Announcement;
use App\Models\Classroom;
use Illuminate\Http\Request;

class AnnouncementController extends Controller
{
    public function index() {
        $announcements = Announcement::with('classroom')->orderByDesc('published_at')->get();
        return view('announcements.index', compact('announcements'));
    }

    public function create() {
        $classrooms = Classroom::orderBy('name')->get();
        return view('announcements.create', compact('classrooms'));
    }

    public function store(Request $request) {
        $validated = $request->validate([
            'title'        => 'required|string|max:255',
            'content'      => 'required|string',
            'type'         => 'required|in:annonce,examen,reunion,paiement',
            'classroom_id' => 'nullable|exists:classrooms,id',
        ]);

        $validated['published_at'] = now();

        Announcement::create($validated);
        return redirect()->route('announcements.index')->with('success', 'Annonce publiée !');
    }

    public function edit(Announcement $announcement) {
        $classrooms = Classroom::orderBy('name')->get();
        return view('announcements.edit', compact('announcement', 'classrooms'));
    }

    public function update(Request $request, Announcement $announcement) {
        $validated = $request->validate([
            'title'        => 'required|string|max:255',
            'content'      => 'required|string',
            'type'         => 'required|in:annonce,examen,reunion,paiement',
            'classroom_id' => 'nullable|exists:classrooms,id',
        ]);

        $announcement->update($validated);
        return redirect()->route('announcements.index')->with('success', 'Annonce mise à jour !');
    }

    public function destroy(Announcement $announcement) {
        $announcement->delete();
        return redirect()->route('announcements.index')->with('success', 'Annonce supprimée !');
    }
}
