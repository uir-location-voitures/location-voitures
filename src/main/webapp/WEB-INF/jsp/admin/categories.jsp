<%@ include file="/WEB-INF/jsp/commun/taglibs.jspf" %>
<c:set var="titre" value="Catégories"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>
<h1>Catégories de véhicules</h1>
<table>
    <tr><th>N°</th><th>Libellé et description</th><th>Véhicules</th><th></th></tr>
    <c:forEach var="c" items="${categories}">
        <c:set var="nbVehicules" value="${vehiculesParCategorie[c.id]}"/>
        <tr>
            <td>${c.id}</td>
            <td>
                <%-- Modification en ligne (POST + jeton anti-CSRF) --%>
                <form method="post" action="${ctx}/admin/modifierCategorie">
                    <input type="hidden" name="id" value="${c.id}">
                    <input type="hidden" name="jeton" value="${jetonCsrf}">
                    <input name="libelle" value="<c:out value='${c.libelle}'/>" required maxlength="50" style="width:150px">
                    <input name="description" value="<c:out value='${c.description}'/>" maxlength="255" style="width:280px">
                    <button class="petit secondaire" type="submit">Enregistrer</button>
                </form>
            </td>
            <td>${nbVehicules}</td>
            <td>
                <c:choose>
                    <c:when test="${nbVehicules == 0}">
                        <form method="post" action="${ctx}/admin/supprimerCategorie"
                              onsubmit="return confirm('Supprimer définitivement la catégorie « ${fn:escapeXml(c.libelle)} » ?');">
                            <input type="hidden" name="id" value="${c.id}">
                            <input type="hidden" name="jeton" value="${jetonCsrf}">
                            <button class="petit danger" type="submit">Supprimer</button>
                        </form>
                    </c:when>
                    <c:otherwise><span class="discret" title="Changez d'abord la catégorie de ses véhicules">non supprimable</span></c:otherwise>
                </c:choose>
            </td>
        </tr>
    </c:forEach>
</table>
<div class="carte large">
    <h2>Ajouter une catégorie</h2>
    <form class="ligne" method="post" action="${ctx}/admin/ajouterCategorie">
        <div><label>Libellé</label><input name="libelle" value="<c:out value='${libelle}'/>" required maxlength="50"></div>
        <div style="flex:1"><label>Description</label><input name="description" value="<c:out value='${description}'/>" style="width:100%"></div>
        <button type="submit">Ajouter</button>
    </form>
</div>
<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
