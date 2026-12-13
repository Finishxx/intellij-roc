// This is a generated file. Not intended for manual editing.
package org.roc.community.roc.psi;

import java.util.List;
import org.jetbrains.annotations.*;
import com.intellij.psi.PsiElement;

public interface RocAssociatedBlock extends PsiElement {

  @NotNull
  List<RocExpectStmt> getExpectStmtList();

  @NotNull
  List<RocTypeDecl> getTypeDeclList();

  @NotNull
  List<RocValueAnnotation> getValueAnnotationList();

  @NotNull
  List<RocValueDecl> getValueDeclList();

  @NotNull
  List<RocWhereAliasDecl> getWhereAliasDeclList();

}
