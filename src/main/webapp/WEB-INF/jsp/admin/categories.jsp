<%@ include file="/WEB-INF/jsp/commun/taglibs.jspf" %>
<c:set var="titre" value="Catégories"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>
<h1>Catégories de véhicules</h1>
<table style="max-width:760px">
    <tr><th>N°</th><th>Libellé</th><th>Description</th></tr>
    <c:forEach var="c" items="${categories}">
        <tr><td>${c.id}</td><td><c:out value="${c.libelle}"/></td><td><c:out value="${c.description}"/></td></tr>
    </c:forEach>
</table>
<div class="carte" style="max-width:760px;margin-top:18px">
    <h2 style="margin-top:0">Ajouter une catégorie</h2>
    <form class="ligne" method="post" action="${ctx}/admin/ajouterCategorie">
        <div><label>Libellé</label><input name="libelle" value="<c:out value='${libelle}'/>" required maxlength="50"></div>
        <div style="flex:1"><label>Description</label><input name="description" value="<c:out value='${description}'/>" style="width:100%"></div>
        <button type="submit">Ajouter</button>
    </form>
</div>
<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
