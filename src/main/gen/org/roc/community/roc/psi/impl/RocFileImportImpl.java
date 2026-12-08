// This is a generated file. Not intended for manual editing.
package org.roc.community.roc.psi.impl;

import java.util.List;
import org.jetbrains.annotations.*;
import com.intellij.lang.ASTNode;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiElementVisitor;
import com.intellij.psi.util.PsiTreeUtil;
import static org.roc.community.roc.psi.RocTypes.*;
import com.intellij.extapi.psi.ASTWrapperPsiElement;
import org.roc.community.roc.psi.*;

public class RocFileImportImpl extends ASTWrapperPsiElement implements RocFileImport {

  public RocFileImportImpl(@NotNull ASTNode node) {
    super(node);
  }

  public void accept(@NotNull RocVisitor visitor) {
    visitor.visitFileImport(this);
  }

  @Override
  public void accept(@NotNull PsiElementVisitor visitor) {
    if (visitor instanceof RocVisitor) accept((RocVisitor)visitor);
    else super.accept(visitor);
  }

  @Override
  @Nullable
  public RocFileImportType getFileImportType() {
    return findChildByClass(RocFileImportType.class);
  }

  @Override
  @NotNull
  public RocPlainString getPlainString() {
    return findNotNullChildByClass(RocPlainString.class);
  }

  @Override
  @Nullable
  public PsiElement getLowerIdent() {
    return findChildByType(LOWER_IDENT);
  }

}
