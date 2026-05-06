describe('Gestion des étudiants', () => {
  beforeEach(() => {
    // Assurer que l'API est disponible via la gateway
    cy.request('GET', 'http://localhost:8080/api/etudiants').as('apiCheck');
  });

  it('affiche la page d\'accueil', () => {
    cy.visit('/');
    cy.contains('Gestion des étudiants').should('be.visible');
    cy.contains('Application Next.js connectée à la gateway Spring Cloud').should('be.visible');
  });

  it('affiche la liste des étudiants', () => {
    cy.visit('/');
    cy.get('[data-testid="etudiant-list"]').should('be.visible');
    // Vérifier qu'il y a au moins un élément dans la liste ou un message approprié
    cy.get('body').should('contain', 'Liste des étudiants');
  });

  it('gère les erreurs de chargement', () => {
    // Simuler une erreur API en visitant une URL qui n'existe pas
    cy.intercept('GET', 'http://localhost:8080/api/etudiants', { statusCode: 500 });
    cy.visit('/');
    // L'application devrait gérer l'erreur gracieusement
    cy.get('body').should('not.contain', 'Chargement...');
  });

  it('vérifie la connectivité avec l\'API Gateway', () => {
    cy.request('GET', 'http://localhost:8080/api/etudiants')
      .should((response) => {
        expect(response.status).to.eq(200);
        expect(response.body).to.be.an('array');
      });
  });

  it('teste la navigation et l\'affichage des données', () => {
    cy.visit('/');

    // Attendre que les données se chargent
    cy.get('body').should('not.contain', 'Chargement...');

    // Vérifier que la page contient les éléments attendus
    cy.contains('Gestion des étudiants').should('be.visible');

    // Tester la présence de la section liste
    cy.get('body').should('contain', 'Liste des étudiants');
  });
});