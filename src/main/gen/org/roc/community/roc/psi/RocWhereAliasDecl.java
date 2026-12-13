// This is a generated file. Not intended for manual editing.
package org.roc.community.roc.psi;

import java.util.List;
import org.jetbrains.annotations.*;
import com.intellij.psi.PsiElement;

public interface RocWhereAliasDecl extends PsiElement {

  @Nullable
  RocAssociatedBlock getAssociatedBlock();

  @Nullable
  RocTypeHeaderArgs getTypeHeaderArgs();

  @Nullable
  RocWhereClause getWhereClause();

  @Nullable
  PsiElement getDotUpperIdent();

  @NotNull
  PsiElement getLowerIdent();

  @Nullable
  PsiElement getNoSpaceDotUpperIdent();

}
