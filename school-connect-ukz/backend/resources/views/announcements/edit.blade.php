<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Modifier une annonce</title>
    <style>
        .form-group { margin-bottom: 15px; }
        label { display: block; margin-bottom: 5px; font-weight: bold; }
        input, select, textarea { width: 100%; padding: 8px; box-sizing: border-box; font-family: inherit; }
        textarea { resize: vertical; }
        .btn { padding: 10px 15px; color: white; border: none; cursor: pointer; text-decoration: none; border-radius: 3px; }
        .btn-submit { background-color: green; }
        .btn-back { background-color: gray; }
    </style>
</head>
<body>
    <h1>Modifier l'annonce</h1>

    <form action="{{ route('announcements.update', $announcement->id) }}" method="POST">
        @csrf
        @method('PUT')

        <div class="form-group">
            <label for="title">Titre</label>
            <input type="text" name="title" id="title" value="{{ $announcement->title }}" required>
        </div>

        <div class="form-group">
            <label for="content">Contenu</label>
            <textarea name="content" id="content" rows="5" required>{{ $announcement->content }}</textarea>
        </div>

        <div class="form-group">
            <label for="type">Type</label>
            <select name="type" id="type" required>
                <option value="annonce" {{ $announcement->type == 'annonce' ? 'selected' : '' }}>Annonce générale</option>
                <option value="examen" {{ $announcement->type == 'examen' ? 'selected' : '' }}>Examen</option>
                <option value="reunion" {{ $announcement->type == 'reunion' ? 'selected' : '' }}>Réunion</option>
                <option value="paiement" {{ $announcement->type == 'paiement' ? 'selected' : '' }}>Paiement (échéance)</option>
            </select>
        </div>

        <div class="form-group">
            <label for="classroom_id">Destinataires</label>
            <select name="classroom_id" id="classroom_id">
                <option value="">-- Toute l'école --</option>
                @foreach($classrooms as $classroom)
                    <option value="{{ $classroom->id }}" {{ $announcement->classroom_id == $classroom->id ? 'selected' : '' }}>
                        Classe {{ $classroom->name }} uniquement
                    </option>
                @endforeach
            </select>
        </div>

        <button type="submit" class="btn btn-submit">Enregistrer les modifications</button>
        <a href="{{ route('announcements.index') }}" class="btn btn-back">Retour</a>
    </form>
</body>
</html>
