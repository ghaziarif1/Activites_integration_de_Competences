import 'dart:convert';

import 'package:flutter/material.dart';
import 'package:http/http.dart' as http;

void main() {
  runApp(const EtudiantApp());
}

class Etudiant {
  final String cin;
  final String nom;
  final String dateNaissance;

  Etudiant({
    required this.cin,
    required this.nom,
    required this.dateNaissance,
  });

  factory Etudiant.fromJson(Map<String, dynamic> json) {
    return Etudiant(
      cin: json['cin'] as String,
      nom: json['nom'] as String,
      dateNaissance: json['dateNaissance'] as String,
    );
  }
}

class EtudiantApp extends StatelessWidget {
  const EtudiantApp({super.key});

  static const String apiUrl = 'http://10.0.2.2:8085/api/etudiants';

  Future<List<Etudiant>> fetchEtudiants() async {
    final response = await http.get(Uri.parse(apiUrl));

    if (response.statusCode == 200) {
      final List<dynamic> data = jsonDecode(response.body);
      return data.map((json) => Etudiant.fromJson(json as Map<String, dynamic>)).toList();
    }

    throw Exception('Échec du chargement des étudiants');
  }

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'Liste des étudiants',
      theme: ThemeData(primarySwatch: Colors.blue),
      home: Scaffold(
        appBar: AppBar(title: const Text('Étudiants')),
        body: FutureBuilder<List<Etudiant>>(
          future: fetchEtudiants(),
          builder: (context, snapshot) {
            if (snapshot.connectionState == ConnectionState.waiting) {
              return const Center(child: CircularProgressIndicator());
            }
            if (snapshot.hasError) {
              return Center(child: Text('Erreur : ${snapshot.error}'));
            }
            final etudiants = snapshot.data ?? [];
            return ListView.builder(
              itemCount: etudiants.length,
              itemBuilder: (context, index) {
                final etudiant = etudiants[index];
                return Card(
                  margin: const EdgeInsets.symmetric(horizontal: 16, vertical: 8),
                  child: ListTile(
                    title: Text(etudiant.nom),
                    subtitle: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Text('CIN : ${etudiant.cin}'),
                        Text('Date de naissance : ${etudiant.dateNaissance}'),
                      ],
                    ),
                  ),
                );
              },
            );
          },
        ),
      ),
    );
  }
}
