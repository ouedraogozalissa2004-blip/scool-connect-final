<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Liste des Annonces</title>
    <style>
        /* Barre de navigation globale */
        .navbar { background-color: #333; overflow: hidden; padding: 10px; margin-bottom: 20px; border-radius: 4px; }
        .navbar a { float: left; color: #f2f2f2; text-align: center; padding: 10px 16px; text-decoration: none; font-weight: bold; }
        .navbar a:hover { background-color: #ddd; color: black; border-radius: 4px; }
        .navbar a.active { background-color: #04AA6D; color: white; border-radius: 4px; }

        /* Styles de la table et des boutons */
        table { width: 100%; border-collapse: collapse; margin-top: 20px; }
        th, td { border: 1px solid #ccc; padding: 10px; text-align: left; vertical-align: top; }
        th { background-color: #f4f4f4; }
        .btn { padding: 5px 10px; text-decoration: none; border-radius: 3px; display: inline-block; font-size: 14px; }
        .btn-add { background-color: green; color: white; margin-bottom: 10px; }
        .btn-edit { background-color: orange; color: white; }
        .btn-delete { background-color: red; color: white; border: none; cursor: pointer; }
        .badge { padding: 4px 10px; border-radius: 10px; font-size: 12px; font-weight: bold; color: white; }
        .badge-annonce { background-color: #6c757d; }
        .badge-examen { background-color: #dc3545; }
        .badge-reunion { background-color: #0056b3; }
        .badge-paiement { background-color: #fd7e14; }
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
        <a href="{{ route('absences.index') }}">📅 Absences</a>
        <a href="{{ route('payments.index') }}">💰 Paiements</a>
        <a href="{{ route('parents.index') }}">👨‍👩‍👧 Parents</a>
        <a href="{{ route('announcements.index') }}" class="active">📢 Annonces</a>
    </div>

    <h1>Gestion des Annonces</h1>

    @if(session('success'))
        <p style="color: green;">{{ session('success') }}</p>
    @endif

    <a href="{{ route('announcements.create') }}" class="btn btn-add">Publier une annonce</a>

    <table>
        <thead>
            <tr>
                <th>Type</th>
                <th>Titre</th>
                <th>Contenu</th>
                <th>Destinataires</th>
                <th>Publiée le</th>
                <th>Actions</th>
            </tr>
        </thead>
        <tbody>
            @foreach($announcements as $announcement)
                <tr>
                    <td>
                        <span class="badge badge-{{ $announcement->type }}">
                            {{ ucfirst($announcement->type) }}
                        </span>
                    </td>
                    <td><strong>{{ $announcement->title }}</strong></td>
                    <td>{{ \Illuminate\Support\Str::limit($announcement->content, 80) }}</td>
                    <td>
                        @if($announcement->classroom)
                            Classe {{ $announcement->classroom->name }}
                        @else
                            <em>Toute l'école</em>
                        @endif
                    </td>
                    <td>{{ \Carbon\Carbon::parse($announcement->published_at)->format('d/m/Y H:i') }}</td>
                    <td>
                        <a href="{{ route('announcements.edit', $announcement->id) }}" class="btn btn-edit">Modifier</a>
                        <form action="{{ route('announcements.destroy', $announcement->id) }}" method="POST" style="display:inline;" onsubmit="return confirm('Supprimer cette annonce ?');">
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
