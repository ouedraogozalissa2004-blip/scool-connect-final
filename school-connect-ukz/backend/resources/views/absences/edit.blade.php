<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Modifier une absence</title>
    <style>
        .form-group { margin-bottom: 15px; }
        label { display: block; margin-bottom: 5px; font-weight: bold; }
        input, select { width: 100%; padding: 8px; box-sizing: border-box; }
        .form-check { display: flex; align-items: center; gap: 8px; margin-bottom: 15px; }
        .form-check input { width: auto; }
        .btn { padding: 10px 15px; color: white; border: none; cursor: pointer; text-decoration: none; border-radius: 3px; }
        .btn-submit { background-color: green; }
        .btn-back { background-color: gray; }
    </style>
</head>
<body>
    <h1>Modifier l'absence</h1>

    <form action="{{ route('absences.update', $absence->id) }}" method="POST">
        @csrf
        @method('PUT')

        <div class="form-group">
            <label for="student_id">Élève</label>
            <select name="student_id" id="student_id" required>
                @foreach($students as $student)
                    <option value="{{ $student->id }}" {{ $absence->student_id == $student->id ? 'selected' : '' }}>
                        {{ $student->first_name }} {{ $student->last_name }} ({{ $student->classroom->name ?? 'Sans classe' }})
                    </option>
                @endforeach
            </select>
        </div>

        <div class="form-group">
            <label for="date">Date de l'absence</label>
            <input type="date" name="date" id="date" value="{{ \Carbon\Carbon::parse($absence->date)->format('Y-m-d') }}" required>
        </div>

        <div class="form-group">
            <label for="reason">Motif (facultatif)</label>
            <input type="text" name="reason" id="reason" value="{{ $absence->reason }}" placeholder="Ex : Maladie, rendez-vous médical...">
        </div>

        <div class="form-check">
            <input type="checkbox" name="justified" id="justified" value="1" {{ $absence->justified ? 'checked' : '' }}>
            <label for="justified" style="margin-bottom: 0;">Absence justifiée</label>
        </div>

        <button type="submit" class="btn btn-submit">Enregistrer les modifications</button>
        <a href="{{ route('absences.index') }}" class="btn btn-back">Retour</a>
    </form>
</body>
</html>
