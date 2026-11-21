<%@ include file="/WEB-INF/jsp/commun/taglibs.jspf" %>
<c:set var="titre" value="Connexion"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>
<div class="carte etroit">
    <h1>Connexion</h1>
    <form method="post" action="${ctx}/connexion">
        <div class="champ"><label for="email">Email</label>
            <input id="email" type="email" name="email" value="<c:out value='${email}'/>" required autofocus></div>
        <div class="champ"><label for="mdp">Mot de passe</label>
            <input id="mdp" type="password" name="motDePasse" required></div>
        <button type="submit">Se connecter</button>
    </form>
    <p class="discret">Pas encore de compte ? <a href="${ctx}/inscription">Créer un compte client</a></p>
    <p class="discret">Démo : admin@agence.ma / admin123 — agents : agent123 — clients : client123</p>
</div>
<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
