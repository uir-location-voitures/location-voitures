<%@ include file="/WEB-INF/jsp/commun/taglibs.jspf" %>
<c:set var="titre" value="Maintenance"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>
<h1>Maintenance : <c:out value="${vehicule.libelle}"/></h1>
<p>Statut actuel : <strong>${vehicule.statut}</strong> · ${vehicule.kilometrage} km</p>

<div class="carte">
    <h2 style="margin-top:0">Programmer une maintenance</h2>
    <form class="ligne" method="post" action="${ctx}/agent/mettreEnMaintenance">
        <input type="hidden" name="id" value="${vehicule.id}">
        <div><label>Type</label>
            <select name="typeMaintenance"><c:forEach var="x" items="${typesMaintenance}"><option ${typeMaintenance == x ? 'selected' : ''}>${x}</option></c:forEach></select></div>
        <div><label>Début</label><input type="date" name="debutMaintenance" value="<c:out value='${debutMaintenance}'/>" required></div>
        <div><label>Fin (vide = en cours)</label><input type="date" name="finMaintenance" value="<c:out value='${finMaintenance}'/>"></div>
        <div><label>Coût (MAD)</label><input type="number" min="0" step="0.01" name="cout" value="<c:out value='${cout}'/>" style="width:120px"></div>
        <div><label>Description</label><input name="description" value="<c:out value='${description}'/>"></div>
        <button type="submit">Enregistrer</button>
    </form>
</div>

<h2>Historique</h2>
<table>
    <tr><th>Type</th><th>Début</th><th>Fin</th><th>Kilométrage</th><th>Coût</th><th>Description</th><th></th></tr>
    <c:forEach var="m" items="${maintenances}">
        <tr>
            <td>${m.type}</td>
            <td>${m.dateDebut}</td>
            <td>${empty m.dateFin ? 'en cours' : m.dateFin}</td>
            <td>${m.kilometrage} km</td>
            <td>${m.cout} MAD</td>
            <td><c:out value="${m.description}"/></td>
            <td>
                <c:if test="${m.estEnCours()}">
                    <form method="post" action="${ctx}/agent/terminerMaintenance">
                        <input type="hidden" name="id" value="${vehicule.id}">
                        <input type="hidden" name="idMaintenance" value="${m.id}">
                        <button class="petit" type="submit">Terminer</button>
                    </form>
                </c:if>
            </td>
        </tr>
    </c:forEach>
</table>
<p><a class="bouton secondaire" href="${ctx}/agent/flotte">Retour à la flotte</a></p>
<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
