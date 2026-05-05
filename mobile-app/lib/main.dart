import 'dart:convert';

import 'package:flutter/material.dart';
import 'package:http/http.dart' as http;

void main() {
  runApp(const EtudiantApp());
}

class Departement {
  final int id;
  final String nom;

  Departement({required this.id, required this.nom});

  factory Departement.fromJson(Map<String, dynamic> json) {
    return Departement(
      id: json['id'] as int,
      nom: json['nom'] as String,
    );
  }
}

class Etudiant {
  final String cin;
  final String nom;
  final String dateNaissance;
  final int? departementId;
  final String? departementNom;

  Etudiant({
    required this.cin,
    required this.nom,
    required this.dateNaissance,
    this.departementId,
    this.departementNom,
  });

  factory Etudiant.fromJson(Map<String, dynamic> json) {
    return Etudiant(
      cin: json['cin'] as String,
      nom: json['nom'] as String,
      dateNaissance: json['dateNaissance'] as String,
      departementId: json['departementId'] as int?,
      departementNom: json['departementNom'] as String?,
    );
  }
}

class EtudiantApp extends StatefulWidget {
  const EtudiantApp({super.key});

  @override
  State<EtudiantApp> createState() => _EtudiantAppState();
}

class _EtudiantAppState extends State<EtudiantApp> {
  static const String baseUrl = 'http://10.0.2.2:8080/api';
  late Future<List<Departement>> departmentsFuture;
  late Future<List<Etudiant>> studentsFuture;
  Departement? selectedDepartement;

  @override
  void initState() {
    super.initState();
    departmentsFuture = fetchDepartments();
    studentsFuture = fetchEtudiants();
  }

  Future<List<Departement>> fetchDepartments() async {
    final response = await http.get(Uri.parse('$baseUrl/departements'));

    if (response.statusCode == 200) {
      final List<dynamic> data = jsonDecode(response.body);
      return data.map((json) => Departement.fromJson(json as Map<String, dynamic>)).toList();
    }
    throw Exception('Échec du chargement des départements');
  }

  Future<List<Etudiant>> fetchEtudiants() async {
    final response = await http.get(Uri.parse('$baseUrl/etudiants'));

    if (response.statusCode == 200) {
      final List<dynamic> data = jsonDecode(response.body);
      return data.map((json) => Etudiant.fromJson(json as Map<String, dynamic>)).toList();
    }
    throw Exception('Échec du chargement des étudiants');
  }

  List<Etudiant> filteredEtudiants(List<Etudiant> etudiants) {
    if (selectedDepartement == null) {
      return etudiants;
    }
    return etudiants.where((etudiant) => etudiant.departementId == selectedDepartement!.id).toList();
  }

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'Liste des étudiants',
      theme: ThemeData(primarySwatch: Colors.blue),
      home: Scaffold(
        appBar: AppBar(title: const Text('Étudiants par département')),
        body: Padding(
          padding: const EdgeInsets.all(16.0),
          child: Column(
            children: [
              FutureBuilder<List<Departement>>(
                future: departmentsFuture,
                builder: (context, snapshot) {
                  if (snapshot.connectionState == ConnectionState.waiting) {
                    return const Center(child: CircularProgressIndicator());
                  }
                  if (snapshot.hasError) {
                    return Text('Erreur départements : ${snapshot.error}');
                  }
                  final departments = snapshot.data ?? [];
                  return DropdownButton<Departement>(
                    isExpanded: true,
                    value: selectedDepartement,
                    hint: const Text('Sélectionnez un département'),
                    items: [
                      const DropdownMenuItem<Departement>(
                        value: null,
                        child: Text('Tous les départements'),
                      ),
                      ...departments.map(
                        (dept) => DropdownMenuItem<Departement>(
                          value: dept,
                          child: Text(dept.nom),
                        ),
                      ),
                    ],
                    onChanged: (value) {
                      setState(() {
                        selectedDepartement = value;
                      });
                    },
                  );
                },
              ),
              const SizedBox(height: 16),
              Expanded(
                child: FutureBuilder<List<Etudiant>>(
                  future: studentsFuture,
                  builder: (context, snapshot) {
                    if (snapshot.connectionState == ConnectionState.waiting) {
                      return const Center(child: CircularProgressIndicator());
                    }
                    if (snapshot.hasError) {
                      return Text('Erreur étudiants : ${snapshot.error}');
                    }
                    final etudiants = filteredEtudiants(snapshot.data ?? []);
                    if (etudiants.isEmpty) {
                      return const Center(child: Text('Aucun étudiant trouvé.'));
                    }
                    return ListView.builder(
                      itemCount: etudiants.length,
                      itemBuilder: (context, index) {
                        final etudiant = etudiants[index];
                        return Card(
                          margin: const EdgeInsets.symmetric(horizontal: 0, vertical: 8),
                          child: ListTile(
                            title: Text(etudiant.nom),
                            subtitle: Column(
                              crossAxisAlignment: CrossAxisAlignment.start,
                              children: [
                                Text('CIN : ${etudiant.cin}'),
                                Text('Date de naissance : ${etudiant.dateNaissance}'),
                                if (etudiant.departementNom != null)
                                  Text('Département : ${etudiant.departementNom}'),
                              ],
                            ),
                          ),
                        );
                      },
                    );
                  },
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}
