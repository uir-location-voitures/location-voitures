<%@ include file="/WEB-INF/jsp/commun/taglibs.jspf" %>
<c:set var="titre" value="Inscription"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>
<div class="carte formulaire">
    <h1>Créer un compte client</h1>
    <p class="sous-titre">Quelques informations suffisent pour réserver votre premier véhicule.</p>
    <form method="post" action="${ctx}/inscrire">
        <div class="grille">
            <div class="champ"><label>Prénom</label><input name="prenom" value="<c:out value='${prenom}'/>" required></div>
            <div class="champ"><label>Nom</label><input name="nom" value="<c:out value='${nom}'/>" required></div>
            <div class="champ"><label>Email</label><input type="email" name="email" value="<c:out value='${email}'/>" required></div>
            <div class="champ"><label>Téléphone</label><input name="telephone" value="<c:out value='${telephone}'/>"></div>
            <div class="champ"><label>Date de naissance</label><input type="date" name="dateNaissance" value="<c:out value='${dateNaissance}'/>" required></div>
            <div class="champ"><label>N° de permis</label><input name="numeroPermis" value="<c:out value='${numeroPermis}'/>" required></div>
            <div class="champ"><label>Date d'obtention du permis</label><input type="date" name="datePermis" value="<c:out value='${datePermis}'/>" required></div>
            <div class="champ"><label>Mot de passe (6 caractères min.)</label><input type="password" name="motDePasse" minlength="6" required></div>
        </div>
        <div class="champ"><label>Adresse</label><input name="adresse" value="<c:out value='${adresse}'/>"></div>
        <button type="submit">Créer mon compte</button>
        <a class="bouton secondaire" href="${ctx}/login">Retour</a>
    </form>
</div>
<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
