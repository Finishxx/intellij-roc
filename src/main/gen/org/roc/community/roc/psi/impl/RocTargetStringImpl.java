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

public class RocTargetStringImpl extends ASTWrapperPsiElement implements RocTargetString {

  public RocTargetStringImpl(@NotNull ASTNode node) {
    super(node);
  }

  public void accept(@NotNull RocVisitor visitor) {
    visitor.visitTargetString(this);
  }

  @Override
  public void accept(@NotNull PsiElementVisitor visitor) {
    if (visitor instanceof RocVisitor) accept((RocVisitor)visitor);
    else super.accept(visitor);
  }

  @Override
  @Nullable
  public PsiElement getOpenStringInterpolation() {
    return findChildByType(OPEN_STRING_INTERPOLATION);
  }

  @Override
  @Nullable
  public PsiElement getStringEnd() {
    return findChildByType(STRING_END);
  }

  @Override
  @NotNull
  public PsiElement getStringStart() {
    return findNotNullChildByType(STRING_START);
  }

}
