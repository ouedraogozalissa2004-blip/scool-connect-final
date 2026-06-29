<?php

namespace App\Http\Middleware;

use Closure;
use Illuminate\Http\Request;
use Symfony\Component\HttpFoundation\Response;

class EnsureUserIsParent
{
    /**
     * Vérifie que l'utilisateur authentifié (via le token Sanctum) possède
     * bien le rôle "parent". Les comptes gestionnaire/enseignant n'ont pas
     * accès à l'API mobile.
     */
    public function handle(Request $request, Closure $next): Response
    {
        $user = $request->user();

        if (!$user || !$user->isParent()) {
            return response()->json([
                'message' => 'Accès réservé aux comptes parents.',
            ], 403);
        }

        return $next($request);
    }
}
