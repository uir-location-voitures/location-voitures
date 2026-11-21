<%@ include file="/WEB-INF/jsp/commun/taglibs.jspf" %>
<c:set var="titre" value="Utilisateurs"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>
<h1>Utilisateurs</h1>
<div class="carte">
    <form class="ligne" method="get" action="${ctx}/admin/utilisateurs">
        <div><label>Rôle</label>
            <select name="filtreRole">
                <c:forEach var="r" items="${fn:split('TOUS,CLIENT,AGENT,ADMIN', ',')}">
                    <option ${filtreRole == r ? 'selected' : ''}>${r}</option>
                </c:forEach>
            </select></div>
        <div><label>Nom ou email</label><input name="recherche" value="<c:out value='${recherche}'/>"></div>
        <button class="secondaire" type="submit">Filtrer</button>
    </form>
</div>

<table>
    <tr><th>Nom</th><th>Email</th><th>Rôle</th><th>Inscrit le</th><th>État</th><th></th></tr>
    <c:forEach var="ligne" items="${utilisateurs}">
        <c:set var="u" value="${ligne.utilisateur}"/>
        <tr>
            <td><c:out value="${u.nomComplet}"/></td>
            <td><c:out value="${u.email}"/></td>
            <td>${ligne.role}</td>
            <td>${fn:substring(u.dateCreation, 0, 10)}</td>
            <td>${u.actif ? '<span class="badge vert">actif</span>' : '<span class="badge gris">désactivé</span>'}</td>
            <td>
                <form method="post" action="${ctx}/admin/${u.actif ? 'desactiver' : 'reactiver'}">
                    <input type="hidden" name="id" value="${u.id}">
                    <input type="hidden" name="filtreRole" value="${filtreRole}">
                    <button class="petit secondaire" type="submit">${u.actif ? 'Désactiver' : 'Réactiver'}</button>
                </form>
            </td>
        </tr>
    </c:forEach>
</table>
<p class="discret">200 lignes maximum : utilisez le filtre pour trouver un client.</p>

<div class="carte" style="max-width:760px">
    <h2 style="margin-top:0">Créer un compte agent</h2>
    <form method="post" action="${ctx}/admin/creerAgent">
        <div class="grille">
            <div class="champ"><label>Prénom</label><input name="prenom" value="<c:out value='${prenom}'/>" required></div>
            <div class="champ"><label>Nom</label><input name="nom" value="<c:out value='${nom}'/>" required></div>
            <div class="champ"><label>Email</label><input type="email" name="email" value="<c:out value='${email}'/>" required></div>
            <div class="champ"><label>Téléphone</label><input name="telephone" value="<c:out value='${telephone}'/>"></div>
            <div class="champ"><label>Matricule (ex. AGT-009)</label><input name="matricule" value="<c:out value='${matricule}'/>" required></div>
            <div class="champ"><label>Mot de passe</label><input type="password" name="motDePasse" minlength="6" required></div>
        </div>
        <button type="submit">Créer l'agent</button>
    </form>
</div>
<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
