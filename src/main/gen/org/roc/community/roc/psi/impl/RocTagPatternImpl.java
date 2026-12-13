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

public class RocTagPatternImpl extends ASTWrapperPsiElement implements RocTagPattern {

  public RocTagPatternImpl(@NotNull ASTNode node) {
    super(node);
  }

  public void accept(@NotNull RocVisitor visitor) {
    visitor.visitTagPattern(this);
  }

  @Override
  public void accept(@NotNull PsiElementVisitor visitor) {
    if (visitor instanceof RocVisitor) accept((RocVisitor)visitor);
    else super.accept(visitor);
  }

  @Override
  @Nullable
  public RocNominalPatternBacking getNominalPatternBacking() {
    return findChildByClass(RocNominalPatternBacking.class);
  }

  @Override
  @Nullable
  public RocTagPatternArgs getTagPatternArgs() {
    return findChildByClass(RocTagPatternArgs.class);
  }

  @Override
  @NotNull
  public PsiElement getUpperIdent() {
    return findNotNullChildByType(UPPER_IDENT);
  }

}
