<?php

namespace App\Http\Controllers\Api\Concerns;

use App\Models\Student;
use Illuminate\Auth\Access\AuthorizationException;
use Illuminate\Http\Request;

trait AuthorizesStudentAccess
{
    /**
     * Empêche un parent de consulter les informations d'un élève qui n'est
     * pas le sien, simplement en changeant l'identifiant dans l'URL.
     *
     * @throws AuthorizationException
     */
    protected function authorizeStudentAccess(Request $request, Student $student): void
    {
        if ($student->parent_id !== $request->user()->id) {
            throw new AuthorizationException('Cet élève n\'est pas rattaché à votre compte.');
        }
    }
}
