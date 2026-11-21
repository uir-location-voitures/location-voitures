<%@ include file="/WEB-INF/jsp/commun/taglibs.jspf" %>
<c:set var="titre" value="Accès interdit"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>
<div class="carte etroit">
    <h1>Accès interdit</h1>
    <p>Cette page n'est pas accessible avec votre compte.</p>
    <a class="bouton" href="${ctx}/login">Retour à mon espace</a>
</div>
<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
