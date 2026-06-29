{{-- $students : collection de tous les élèves (avec leur classe chargée) --}}
{{-- $linkedStudentIds : tableau des id d'élèves déjà rattachés à ce parent --}}
<div class="mb-6">
    <label class="block text-sm font-medium text-gray-700 mb-2">
        Enfant(s) rattaché(s) à ce compte
    </label>
    <p class="text-xs text-gray-500 mb-3">
        Cochez un ou plusieurs élèves. Si un élève est déjà rattaché à un autre parent, le cocher ici le rattachera à celui-ci à la place.
    </p>

    <div class="border border-gray-200 rounded-md max-h-80 overflow-y-auto divide-y divide-gray-100">
        @forelse($students as $student)
            <label class="flex items-center gap-3 px-4 py-3 hover:bg-gray-50 cursor-pointer">
                <input
                    type="checkbox"
                    name="children[]"
                    value="{{ $student->id }}"
                    {{ in_array($student->id, $linkedStudentIds) ? 'checked' : '' }}
                    class="h-4 w-4 rounded border-gray-300 text-green-600 focus:ring-green-500"
                >
                <span class="text-sm text-gray-800">
                    {{ $student->first_name }} {{ $student->last_name }}
                    <span class="text-gray-400">— {{ $student->classroom->name ?? 'Classe non définie' }}</span>
                    @if($student->parent_id && !in_array($student->id, $linkedStudentIds))
                        <span class="text-amber-600 text-xs">(déjà rattaché à un autre parent)</span>
                    @endif
                </span>
            </label>
        @empty
            <p class="px-4 py-3 text-sm text-gray-500">Aucun élève enregistré pour le moment.</p>
        @endforelse
    </div>
</div>
