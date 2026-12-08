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

public class RocImportStatementImpl extends ASTWrapperPsiElement implements RocImportStatement {

  public RocImportStatementImpl(@NotNull ASTNode node) {
    super(node);
  }

  public void accept(@NotNull RocVisitor visitor) {
    visitor.visitImportStatement(this);
  }

  @Override
  public void accept(@NotNull PsiElementVisitor visitor) {
    if (visitor instanceof RocVisitor) accept((RocVisitor)visitor);
    else super.accept(visitor);
  }

  @Override
  @Nullable
  public RocFileImport getFileImport() {
    return findChildByClass(RocFileImport.class);
  }

  @Override
  @Nullable
  public RocImportAlias getImportAlias() {
    return findChildByClass(RocImportAlias.class);
  }

  @Override
  @Nullable
  public RocImportExposing getImportExposing() {
    return findChildByClass(RocImportExposing.class);
  }

  @Override
  @Nullable
  public RocModuleName getModuleName() {
    return findChildByClass(RocModuleName.class);
  }

}
