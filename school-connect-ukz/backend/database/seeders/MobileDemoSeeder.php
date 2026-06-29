<?php

namespace Database\Seeders;

use App\Models\Announcement;
use App\Models\Classroom;
use App\Models\Grade;
use App\Models\Student;
use App\Models\User;
use Illuminate\Database\Console\Seeds\WithoutModelEvents;
use Illuminate\Database\Seeder;
use Illuminate\Support\Facades\Hash;

class MobileDemoSeeder extends Seeder
{
    use WithoutModelEvents;

    /**
     * Données de démonstration pour tester l'application mobile (espace parent) :
     * - deux comptes parents
     * - rattachement de quelques élèves existants à ces comptes
     * - quelques notes supplémentaires (trimestres 2 et 3) pour des moyennes réalistes
     * - des absences et des annonces
     */
    public function run(): void
    {
        if (Student::count() === 0) {
            $this->command->warn('Aucun élève en base : exécutez ClassroomSeeder/SubjectSeeder/StudentSeeder avant MobileDemoSeeder.');
            return;
        }

        // 1. Comptes parents de démonstration
        $parent1 = User::firstOrCreate(
            ['email' => 'parent1@ukz.bf'],
            ['name' => 'Aminata Traoré', 'password' => Hash::make('password'), 'role' => 'parent']
        );

        $parent2 = User::firstOrCreate(
            ['email' => 'parent2@ukz.bf'],
            ['name' => 'Boukary Ouédraogo', 'password' => Hash::make('password'), 'role' => 'parent']
        );

        // 2. Rattachement de quelques élèves existants à chaque parent
        //    - parent1 : 2 enfants dans des classes différentes
        //    - parent2 : 1 enfant
        $studentsForParent1 = Student::whereNull('parent_id')->inRandomOrder()->take(2)->get();
        foreach ($studentsForParent1 as $student) {
            $student->update(['parent_id' => $parent1->id]);
        }

        $studentForParent2 = Student::whereNull('parent_id')->inRandomOrder()->first();
        $studentForParent2?->update(['parent_id' => $parent2->id]);

        $demoStudents = Student::whereIn('parent_id', [$parent1->id, $parent2->id])->get();

        foreach ($demoStudents as $student) {
            $this->addExtraGrades($student);
            $this->addAbsences($student);
        }

        // 3. Annonces : certaines générales, d'autres ciblant une classe précise
        Announcement::firstOrCreate(
            ['title' => 'Réunion de rentrée des parents'],
            [
                'content' => "Une réunion générale des parents d'élèves se tiendra le samedi à 9h dans la cour de l'école. Votre présence est vivement souhaitée.",
                'type' => 'reunion',
                'classroom_id' => null,
                'published_at' => now()->subDays(5),
            ]
        );

        Announcement::firstOrCreate(
            ['title' => 'Échéance des frais de scolarité du 2e trimestre'],
            [
                'content' => 'Merci de régulariser le paiement des frais de scolarité du 2e trimestre avant la fin du mois auprès du bureau de la comptabilité.',
                'type' => 'paiement',
                'classroom_id' => null,
                'published_at' => now()->subDays(2),
            ]
        );

        $classroom = Classroom::inRandomOrder()->first();
        if ($classroom) {
            Announcement::firstOrCreate(
                ['title' => "Composition du 2e trimestre - {$classroom->name}"],
                [
                    'content' => "Les épreuves de composition du 2e trimestre pour la classe de {$classroom->name} débuteront lundi prochain. Merci de veiller à la révision des leçons avec vos enfants.",
                    'type' => 'examen',
                    'classroom_id' => $classroom->id,
                    'published_at' => now()->subDay(),
                ]
            );
        }

        $this->command->info('Comptes parents de démonstration : parent1@ukz.bf / parent2@ukz.bf (mot de passe : password)');
    }

    /**
     * Ajoute des notes de trimestre 2 et 3 pour que les moyennes par trimestre
     * soient testables côté mobile (le seeder de base ne génère que le trimestre 1).
     */
    private function addExtraGrades(Student $student): void
    {
        $subjects = $student->classroom->subjects;
        $className = $student->classroom->name ?? '';
        [$min, $max] = in_array($className, ['CP1', 'CP2', 'CE1', 'CE2']) ? [5, 10] : [9, 20];

        foreach ([2, 3] as $quarter) {
            foreach ($subjects as $subject) {
                Grade::firstOrCreate(
                    ['student_id' => $student->id, 'subject_id' => $subject->id, 'quarter' => $quarter],
                    ['score' => rand($min, $max)]
                );
            }
        }
    }

    private function addAbsences(Student $student): void
    {
        $student->absences()->firstOrCreate(
            ['date' => now()->subDays(10)->toDateString()],
            ['reason' => 'Maladie', 'justified' => true]
        );

        $student->absences()->firstOrCreate(
            ['date' => now()->subDays(3)->toDateString()],
            ['reason' => null, 'justified' => false]
        );
    }
}
