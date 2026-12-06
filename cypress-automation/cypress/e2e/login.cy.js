describe('CY01 - WebGoat login interface', () => {
  it('shows the login controls and registration link', () => {
    cy.visit('/WebGoat/login');

    cy.title().should('contain', 'Login');
    cy.get('#exampleInputEmail1').should('be.visible');
    cy.get('#exampleInputPassword1').should('be.visible');
    cy.contains('button[type="submit"]', 'Sign in').should('be.visible');
    cy.get('a[href="/WebGoat/registration"]').should('be.visible');
  });
});
