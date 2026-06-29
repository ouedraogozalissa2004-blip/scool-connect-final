<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Liste des Absences</title>
    <style>
        /* Barre de navigation globale */
        .navbar { background-color: #333; overflow: hidden; padding: 10px; margin-bottom: 20px; border-radius: 4px; }
        .navbar a { float: left; color: #f2f2f2; text-align: center; padding: 10px 16px; text-decoration: none; font-weight: bold; }
        .navbar a:hover { background-color: #ddd; color: black; border-radius: 4px; }
        .navbar a.active { background-color: #04AA6D; color: white; border-radius: 4px; }

        /* Styles de la table et des boutons */
        table { width: 100%; border-collapse: collapse; margin-top: 20px; }
        th, td { border: 1px solid #ccc; padding: 10px; text-align: left; }
        th { background-color: #f4f4f4; }
        .btn { padding: 5px 10px; text-decoration: none; border-radius: 3px; display: inline-block; font-size: 14px; }
        .btn-add { background-color: green; color: white; margin-bottom: 10px; }
        .btn-edit { background-color: orange; color: white; }
        .btn-delete { background-color: red; color: white; border: none; cursor: pointer; }
        .badge { padding: 4px 10px; border-radius: 10px; font-size: 12px; font-weight: bold; color: white; }
        .badge-justified { background-color: #28a745; }
        .badge-unjustified { background-color: #dc3545; }
    </style>
</head>
<body>

    <!-- Barre de navigation commune -->
    <div class="navbar">
        <a href="{{ url('/') }}">🏠 Accueil</a>
        <a href="{{ route('classrooms.index') }}">🏫 Classes</a>
        <a href="{{ route('students.index') }}">👨‍🎓 Élèves</a>
        <a href="{{ route('subjects.index') }}">📚 Matières</a>
        <a href="{{ route('grades.index') }}">📝 Notes</a>
        <a href="{{ route('absences.index') }}" class="active">📅 Absences</a>
        <a href="{{ route('payments.index') }}">💰 Paiements</a>
        <a href="{{ route('parents.index') }}">👨‍👩‍👧 Parents</a>
        <a href="{{ route('announcements.index') }}">📢 Annonces</a>
    </div>

    <h1>Gestion des Absences</h1>

    @if(session('success'))
        <p style="color: green;">{{ session('success') }}</p>
    @endif

    <a href="{{ route('absences.create') }}" class="btn btn-add">Enregistrer une absence</a>

    <table>
        <thead>
            <tr>
                <th>Élève</th>
                <th>Classe</th>
                <th>Date</th>
                <th>Motif</th>
                <th>Statut</th>
                <th>Actions</th>
            </tr>
        </thead>
        <tbody>
            @foreach($absences as $absence)
                <tr>
                    <td>{{ $absence->student->first_name ?? '' }} {{ $absence->student->last_name ?? 'Inconnu' }}</td>
                    <td>
                        <span style="font-weight: bold; color: #0056b3;">
                            {{ $absence->student->classroom->name ?? 'Non définie' }}
                        </span>
                    </td>
                    <td>{{ \Carbon\Carbon::parse($absence->date)->format('d/m/Y') }}</td>
                    <td>{{ $absence->reason ?? '—' }}</td>
                    <td>
                        @if($absence->justified)
                            <span class="badge badge-justified">Justifiée</span>
                        @else
                            <span class="badge badge-unjustified">Non justifiée</span>
                        @endif
                    </td>
                    <td>
                        <a href="{{ route('absences.edit', $absence->id) }}" class="btn btn-edit">Modifier</a>
                        <form action="{{ route('absences.destroy', $absence->id) }}" method="POST" style="display:inline;" onsubmit="return confirm('Supprimer cette absence ?');">
                            @csrf
                            @method('DELETE')
                            <button type="submit" class="btn btn-delete">Supprimer</button>
                        </form>
                    </td>
                </tr>
            @endforeach
        </tbody>
    </table>
</body>
</html>
