@extends('layouts.app')

@section('content')
<div class="max-w-2xl mx-auto py-8 px-4 sm:px-6 lg:px-8">

    <h1 class="text-2xl font-bold text-gray-800 mb-6">✏️ Modifier le compte parent</h1>

    @if ($errors->any())
        <div class="mb-4 bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded-md text-sm">
            <ul class="list-disc list-inside">
                @foreach ($errors->all() as $error)
                    <li>{{ $error }}</li>
                @endforeach
            </ul>
        </div>
    @endif

    <form action="{{ route('parents.update', $parent->id) }}" method="POST" class="bg-white shadow rounded-md p-6">
        @csrf
        @method('PUT')

        <div class="mb-4">
            <label for="name" class="block text-sm font-medium text-gray-700 mb-1">Nom complet</label>
            <input type="text" name="name" id="name" value="{{ old('name', $parent->name) }}" required
                   class="w-full rounded-md border-gray-300 shadow-sm focus:border-green-500 focus:ring-green-500">
        </div>

        <div class="mb-4">
            <label for="email" class="block text-sm font-medium text-gray-700 mb-1">E-mail</label>
            <input type="email" name="email" id="email" value="{{ old('email', $parent->email) }}" required
                   class="w-full rounded-md border-gray-300 shadow-sm focus:border-green-500 focus:ring-green-500">
        </div>

        <div class="mb-4">
            <label for="password" class="block text-sm font-medium text-gray-700 mb-1">
                Nouveau mot de passe <span class="text-gray-400">(laisser vide pour ne pas le changer)</span>
            </label>
            <input type="password" name="password" id="password"
                   class="w-full rounded-md border-gray-300 shadow-sm focus:border-green-500 focus:ring-green-500">
        </div>

        <div class="mb-4">
            <label for="password_confirmation" class="block text-sm font-medium text-gray-700 mb-1">
                Confirmer le nouveau mot de passe
            </label>
            <input type="password" name="password_confirmation" id="password_confirmation"
                   class="w-full rounded-md border-gray-300 shadow-sm focus:border-green-500 focus:ring-green-500">
        </div>

        @include('parents._children-checklist')

        <div class="flex gap-3 mt-6">
            <button type="submit" class="bg-green-600 hover:bg-green-700 text-white px-5 py-2 rounded-md text-sm font-semibold">
                Enregistrer
            </button>
            <a href="{{ route('parents.index') }}" class="bg-gray-200 hover:bg-gray-300 text-gray-700 px-5 py-2 rounded-md text-sm font-semibold">
                Annuler
            </a>
        </div>
    </form>

</div>
@endsection
