<%@ include file="/WEB-INF/jsp/commun/taglibs.jspf" %>
<c:set var="titre" value="Modifier un compte"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>
<h1>Compte de <c:out value="${prenom} ${nom}"/></h1>
<p><span class="badge gris">${roleUtilisateur}</span>
   ${actifUtilisateur ? '<span class="badge vert">actif</span>' : '<span class="badge gris">désactivé</span>'}
   <span class="discret">· ${historiqueUtilisateur} enregistrement(s) lié(s) (réservations, locations, modèles IA)</span></p>

<div class="carte large">
    <h2>Informations</h2>
    <form method="post" action="${ctx}/admin/modifierUtilisateur">
        <input type="hidden" name="id" value="${id}">
        <input type="hidden" name="jeton" value="${jetonCsrf}">
        <div class="grille">
            <div class="champ"><label>Prénom</label><input name="prenom" value="<c:out value='${prenom}'/>" required maxlength="50"></div>
            <div class="champ"><label>Nom</label><input name="nom" value="<c:out value='${nom}'/>" required maxlength="50"></div>
            <div class="champ"><label>Email</label><input type="email" name="email" value="<c:out value='${email}'/>" required></div>
            <div class="champ"><label>Téléphone</label><input name="telephone" value="<c:out value='${telephone}'/>"></div>
            <c:if test="${roleUtilisateur == 'AGENT'}">
                <div class="champ"><label>Matricule</label><input name="matricule" value="<c:out value='${matricule}'/>" required maxlength="20"></div>
            </c:if>
            <div class="champ"><label>Nouveau mot de passe (facultatif)</label><input type="password" name="motDePasse" minlength="6" autocomplete="new-password"></div>
        </div>
        <button type="submit">Enregistrer</button>
        <a class="bouton secondaire" href="${ctx}/admin/utilisateurs?filtreRole=TOUS">Retour</a>
    </form>
</div>

<div class="carte large danger-zone">
    <h2>Supprimer le compte</h2>
    <c:choose>
        <c:when test="${historiqueUtilisateur > 0}">
            <p>Ce compte a un historique : il ne peut pas être supprimé définitivement (les réservations et factures
               doivent être conservées). Utilisez « Désactiver » dans la liste des utilisateurs : la personne ne pourra plus se connecter.</p>
        </c:when>
        <c:otherwise>
            <p>Ce compte n'a aucun historique : il peut être supprimé définitivement. Cette action est irréversible.</p>
            <form method="post" action="${ctx}/admin/supprimerUtilisateur"
                  onsubmit="return confirm('Supprimer définitivement ce compte ?');">
                <input type="hidden" name="id" value="${id}">
                <input type="hidden" name="jeton" value="${jetonCsrf}">
                <button class="danger plein-rouge" type="submit">Supprimer définitivement</button>
            </form>
        </c:otherwise>
    </c:choose>
</div>
<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
