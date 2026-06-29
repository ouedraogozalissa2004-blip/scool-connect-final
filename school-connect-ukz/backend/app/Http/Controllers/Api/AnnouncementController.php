<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Api\Concerns\AuthorizesStudentAccess;
use App\Http\Controllers\Controller;
use App\Http\Resources\AnnouncementResource;
use App\Models\Announcement;
use App\Models\Student;
use Illuminate\Http\Request;

class AnnouncementController extends Controller
{
    use AuthorizesStudentAccess;

    /**
     * Annonces générales de l'école + annonces ciblant la classe de l'élève
     * (examens, réunions, échéances de paiement...).
     */
    public function index(Request $request, Student $student)
    {
        $this->authorizeStudentAccess($request, $student);

        $announcements = Announcement::visibleForStudent($student)->get();

        return AnnouncementResource::collection($announcements);
    }
}
