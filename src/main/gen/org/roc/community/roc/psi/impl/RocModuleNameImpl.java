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

public class RocModuleNameImpl extends ASTWrapperPsiElement implements RocModuleName {

  public RocModuleNameImpl(@NotNull ASTNode node) {
    super(node);
  }

  public void accept(@NotNull RocVisitor visitor) {
    visitor.visitModuleName(this);
  }

  @Override
  public void accept(@NotNull PsiElementVisitor visitor) {
    if (visitor instanceof RocVisitor) accept((RocVisitor)visitor);
    else super.accept(visitor);
  }

  @Override
  @NotNull
  public List<RocImportDirectory> getImportDirectoryList() {
    return PsiTreeUtil.getChildrenOfTypeAsList(this, RocImportDirectory.class);
  }

  @Override
  @Nullable
  public RocImportRoot getImportRoot() {
    return findChildByClass(RocImportRoot.class);
  }

  @Override
  @Nullable
  public PsiElement getLowerIdent() {
    return findChildByType(LOWER_IDENT);
  }

  @Override
  @Nullable
  public PsiElement getUpperIdent() {
    return findChildByType(UPPER_IDENT);
  }

}
