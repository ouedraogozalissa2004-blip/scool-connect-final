@extends('layouts.app')

@section('content')
<div class="max-w-6xl mx-auto py-8 px-4 sm:px-6 lg:px-8">

    <div class="flex items-center justify-between mb-6">
        <h1 class="text-2xl font-bold text-gray-800">👨‍👩‍👧 Comptes Parents</h1>
        <a href="{{ route('parents.create') }}"
           class="bg-green-600 hover:bg-green-700 text-white px-4 py-2 rounded-md text-sm font-semibold">
            + Créer un compte parent
        </a>
    </div>

    @if(session('success'))
        <div class="mb-4 bg-green-50 border border-green-200 text-green-700 px-4 py-3 rounded-md text-sm">
            {{ session('success') }}
        </div>
    @endif

    <div class="bg-white shadow rounded-md overflow-hidden">
        <table class="w-full text-sm text-left">
            <thead class="bg-gray-50 text-gray-600 uppercase text-xs">
                <tr>
                    <th class="px-4 py-3">Nom</th>
                    <th class="px-4 py-3">E-mail</th>
                    <th class="px-4 py-3">Enfant(s) rattaché(s)</th>
                    <th class="px-4 py-3 text-right">Actions</th>
                </tr>
            </thead>
            <tbody class="divide-y divide-gray-100">
                @forelse($parents as $parent)
                    <tr>
                        <td class="px-4 py-3 font-medium text-gray-800">{{ $parent->name }}</td>
                        <td class="px-4 py-3 text-gray-600">{{ $parent->email }}</td>
                        <td class="px-4 py-3 text-gray-600">
                            @forelse($parent->students as $child)
                                <span class="inline-block bg-gray-100 rounded-full px-2 py-0.5 text-xs mr-1 mb-1">
                                    {{ $child->first_name }} {{ $child->last_name }}
                                </span>
                            @empty
                                <span class="text-gray-400 italic">Aucun enfant rattaché</span>
                            @endforelse
                        </td>
                        <td class="px-4 py-3 text-right whitespace-nowrap">
                            <a href="{{ route('parents.edit', $parent->id) }}"
                               class="text-orange-600 hover:underline text-sm mr-3">Modifier</a>
                            <form action="{{ route('parents.destroy', $parent->id) }}" method="POST"
                                  class="inline" onsubmit="return confirm('Supprimer ce compte parent ?');">
                                @csrf
                                @method('DELETE')
                                <button type="submit" class="text-red-600 hover:underline text-sm">Supprimer</button>
                            </form>
                        </td>
                    </tr>
                @empty
                    <tr>
                        <td colspan="4" class="px-4 py-6 text-center text-gray-500">
                            Aucun compte parent pour le moment.
                        </td>
                    </tr>
                @endforelse
            </tbody>
        </table>
    </div>

</div>
@endsection
