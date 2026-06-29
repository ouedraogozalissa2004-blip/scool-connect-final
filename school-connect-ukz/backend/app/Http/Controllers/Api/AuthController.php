<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Http\Resources\StudentResource;
use App\Http\Resources\UserResource;
use App\Models\User;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Hash;
use Illuminate\Validation\ValidationException;

class AuthController extends Controller
{
    /**
     * Connexion d'un parent : email + mot de passe, retourne un token Sanctum
     * que l'application mobile stocke et envoie ensuite dans l'en-tête
     * "Authorization: Bearer {token}" de chaque requête.
     */
    public function login(Request $request)
    {
        $credentials = $request->validate([
            'email' => 'required|email',
            'password' => 'required|string',
        ]);

        $user = User::where('email', $credentials['email'])->first();

        if (!$user || !Hash::check($credentials['password'], $user->password)) {
            throw ValidationException::withMessages([
                'email' => ['Identifiants incorrects.'],
            ]);
        }

        if (!$user->isParent()) {
            throw ValidationException::withMessages([
                'email' => ['Ce compte n\'est pas un compte parent.'],
            ]);
        }

        // Un seul token actif par appareil : on nomme le token avec le user-agent
        $token = $user->createToken('school-connect-mobile')->plainTextToken;

        return response()->json([
            'token' => $token,
            'user' => new UserResource($user),
            'children' => StudentResource::collection($user->students()->with('classroom')->get()),
        ]);
    }

    /**
     * Déconnexion : on révoque uniquement le token utilisé pour cette requête.
     */
    public function logout(Request $request)
    {
        $request->user()->currentAccessToken()->delete();

        return response()->json(['message' => 'Déconnexion réussie.']);
    }

    /**
     * Modification du mot de passe par le parent connecté.
     */
    public function changePassword(Request $request)
    {
        $data = $request->validate([
            'current_password' => 'required|string',
            'password' => 'required|string|min:6|confirmed',
        ]);

        $user = $request->user();

        if (!Hash::check($data['current_password'], $user->password)) {
            throw ValidationException::withMessages([
                'current_password' => ['Le mot de passe actuel est incorrect.'],
            ]);
        }

        $user->update(['password' => Hash::make($data['password'])]);

        return response()->json(['message' => 'Mot de passe mis à jour.']);
    }

    /**
     * Profil du parent connecté + liste de ses enfants (utile pour le
     * sélecteur d'élève quand un parent a plusieurs enfants scolarisés).
     */
    public function me(Request $request)
    {
        $user = $request->user();

        return response()->json([
            'user' => new UserResource($user),
            'children' => StudentResource::collection($user->students()->with('classroom')->get()),
        ]);
    }
}
