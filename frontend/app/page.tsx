"use client";

import axios from 'axios';
import { useEffect, useState } from 'react';

const API_BASE = process.env.NEXT_PUBLIC_API_BASE_URL || '';

type Etudiant = {
  id: number;
  nom: string;
  prenom: string;
  departement: string;
  moyenne: number;
};

export default function Home() {
  const [etudiants, setEtudiants] = useState<Etudiant[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    setLoading(true);
    axios
      .get<Etudiant[]>(`${API_BASE}/api/etudiants`)
      .then((response) => setEtudiants(response.data))
      .catch((err) => setError(err.message || 'Erreur de chargement'))
      .finally(() => setLoading(false));
  }, []);

  return (
    <main className="min-h-screen bg-slate-950 px-4 py-10 text-slate-100">
      <div className="mx-auto max-w-6xl rounded-3xl border border-slate-800 bg-slate-900/90 p-8 shadow-2xl shadow-slate-950/20">
        <h1 className="text-4xl font-semibold text-cyan-300">Gestion des étudiants</h1>
        <p className="mt-3 text-slate-400">Application Next.js connectée directement aux services backend via une architecture Kubernetes-native.</p>

        <section className="mt-8 grid gap-6 lg:grid-cols-[1.5fr_0.8fr]">
          <div className="space-y-4">
            <div className="rounded-2xl bg-slate-950/80 p-5 shadow-inner shadow-slate-900/30">
              <h2 className="text-xl font-semibold text-slate-100">Liste des étudiants</h2>
              {loading ? (
                <p className="mt-4 text-slate-400">Chargement...</p>
              ) : error ? (
                <p className="mt-4 text-rose-400">{error}</p>
              ) : (
                <div className="mt-4 space-y-3">
                  {etudiants.length === 0 ? (
                    <p className="text-slate-500">Aucun étudiant trouvé.</p>
                  ) : (
                    <div className="space-y-3">
                      {etudiants.map((etudiant) => (
                        <article key={etudiant.id} className="rounded-3xl border border-slate-800 bg-slate-900/80 p-4">
                          <h3 className="text-lg font-semibold text-cyan-200">{etudiant.prenom} {etudiant.nom}</h3>
                          <p className="text-slate-400">Département: {etudiant.departement}</p>
                          <p className="text-slate-400">Moyenne: {etudiant.moyenne.toFixed(2)}</p>
                        </article>
                      ))}
                    </div>
                  )}
                </div>
              )}
            </div>
          </div>

          <div className="rounded-3xl bg-slate-950/80 p-5 shadow-inner shadow-slate-900/30">
            <h2 className="text-xl font-semibold text-slate-100">Configuration</h2>
            <p className="mt-3 text-slate-400">Base URL de l’API :</p>
            <code className="mt-2 block rounded-2xl bg-slate-900 px-3 py-2 text-sm text-emerald-300">{API_BASE}</code>
            <p className="mt-4 text-slate-400">Endpoints disponibles directement via l'API :</p>
            <ul className="mt-2 list-disc space-y-1 pl-5 text-slate-300">
              <li><strong>/api/etudiants</strong> - liste des étudiants</li>
              <li><strong>/api/notes</strong> - gestion des notes</li>
              <li><strong>/api/grades</strong> - résumés de notes</li>
            </ul>
          </div>
        </section>
      </div>
    </main>
  );
}
