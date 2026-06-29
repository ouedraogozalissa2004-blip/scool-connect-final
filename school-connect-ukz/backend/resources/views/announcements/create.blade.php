<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Publier une annonce</title>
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
    <h1>Publier une nouvelle annonce</h1>

    <form action="{{ route('announcements.store') }}" method="POST">
        @csrf

        <div class="form-group">
            <label for="title">Titre</label>
            <input type="text" name="title" id="title" required placeholder="Ex : Réunion parents-professeurs">
        </div>

        <div class="form-group">
            <label for="content">Contenu</label>
            <textarea name="content" id="content" rows="5" required placeholder="Détails de l'annonce..."></textarea>
        </div>

        <div class="form-group">
            <label for="type">Type</label>
            <select name="type" id="type" required>
                <option value="annonce">Annonce générale</option>
                <option value="examen">Examen</option>
                <option value="reunion">Réunion</option>
                <option value="paiement">Paiement (échéance)</option>
            </select>
        </div>

        <div class="form-group">
            <label for="classroom_id">Destinataires</label>
            <select name="classroom_id" id="classroom_id">
                <option value="">-- Toute l'école --</option>
                @foreach($classrooms as $classroom)
                    <option value="{{ $classroom->id }}">Classe {{ $classroom->name }} uniquement</option>
                @endforeach
            </select>
        </div>

        <button type="submit" class="btn btn-submit">Publier l'annonce</button>
        <a href="{{ route('announcements.index') }}" class="btn btn-back">Retour</a>
    </form>
</body>
</html>
